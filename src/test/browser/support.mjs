// Shared by the specs. The Angular build bundles the plugin's generated imports; here an import map resolves each bare module name to the
// installed package at the version the plugin declares, so the plugin's own import block runs unmodified in Chrome.
import fs from 'node:fs';
import path from 'node:path';
const { openFixture, readFixture, installDependencies, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
export { assertCleanLoad, closeBrowser };
export const dir = process.env.PLUGIN_DIR;

function entryOf(pkg) {
  const e = pkg.exports?.['.'];
  const fromExports = typeof e === 'string' ? e : e?.import?.default ?? (typeof e?.import === 'string' ? e.import : undefined) ?? e?.default;
  return fromExports ?? pkg.module ?? pkg.main ?? 'index.js';
}

/** Maps every installed package, and every subpath of it, to /node_modules/. */
export function importMap(nodeModules) {
  const imports = {};
  const names = fs.readdirSync(nodeModules).flatMap((n) => n.startsWith('@') ? fs.readdirSync(path.join(nodeModules, n)).map((s) => n + '/' + s) : [n]);
  for (const name of names) {
    const file = path.join(nodeModules, name, 'package.json');
    if (!fs.existsSync(file)) continue;
    const pkg = JSON.parse(fs.readFileSync(file, 'utf8'));
    imports[name] = '/node_modules/' + name + '/' + path.posix.normalize(entryOf(pkg)).replace(/^\.\//, '');
    imports[name + '/'] = '/node_modules/' + name + '/';
  }
  return { imports };
}

/** Opens the fixture with the import map in its head. A page error, console error, failed request or alert/confirm dialog is collected. */
export async function open(name, options = {}) {
  const base = readFixture(dir, name);
  const nm = installDependencies(base.deps);
  const html = base.html.replace(/<head>/i, '<head>\n<script type="importmap">' + JSON.stringify(importMap(nm)) + '</script>');
  const dialogs = [];
  const f = await openFixture(dir, name, {
    jwScript: false, // DataTables pages do not load the jw framework script
    ...options,
    baseOverride: { html, deps: base.deps },
    extraRoutes: { '/favicon.ico': (req, res) => { res.writeHead(204); res.end(); return true; }, ...options.extraRoutes },
  });
  f.dialogs = dialogs;
  f.page.on('dialog', (d) => { dialogs.push(d.message()); d.dismiss(); });
  return f;
}

/** Waits until the plugin's import block has run and DataTable is defined, or fails with what went wrong. */
export async function ready(f) {
  try {
    await f.page.waitForFunction(() => window.dataTablesReady === true, undefined, { timeout: 15000 });
  } catch (e) {
    throw new Error('the plugin import block did not run: ' + JSON.stringify({ pageErrors: f.pageErrors, consoleErrors: f.consoleErrors, failed: f.failedRequests }));
  }
}
