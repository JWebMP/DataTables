import test from 'node:test';
import assert from 'node:assert/strict';
import { open, ready, assertCleanLoad, closeBrowser } from './support.mjs';

test.after(closeBrowser);

/** What the generated component does for each table: new DataTable('#id', {...dtOptions}). */
const INIT = `window.tables = {};
DataTable.ext.errMode = 'throw';
window.init = (id, mutate) => { const o = { ...window.tableOptions[id] }; if (mutate) mutate(o); return window.tables[id] = new DataTable('#' + id, o); };
window.rows = (id) => [...document.querySelectorAll('#' + id + ' tbody tr')].map((r) => [...r.children].map((c) => c.textContent.trim()).join('|'));
window.wrap = (id) => document.getElementById(id).closest('.dt-container');`;

async function loaded(options) {
  const f = await open('datatables-tables', options);
  await ready(f);
  await f.page.evaluate(INIT);
  return f;
}

test('the plugin import block loads DataTables 2.3.8 and every extension it imports, with a clean console', async () => {
  const f = await loaded();
  try {
    assertCleanLoad(f);
    const r = await f.page.evaluate(() => ({
      version: DataTable.version,
      missing: [...(typeof DataTable.select === 'object' ? [] : ['select']), ...['Buttons', 'SearchPanes', 'FixedHeader', 'FixedColumns', 'ColReorder', 'Responsive', 'RowGroup', 'RowReorder', 'Scroller', 'SearchBuilder', 'StateRestore', 'AutoFill']
        .filter((n) => typeof DataTable[n] !== 'function')],
      buttons: ['copyHtml5', 'csvHtml5', 'excelHtml5', 'pdfHtml5', 'print', 'colvis'].filter((n) => !DataTable.ext.buttons[n]),
      jquery: window.jQuery?.fn?.jquery,
    }));
    assert.equal(r.version, '2.3.8');
    assert.deepEqual(r.missing, [], 'extensions the generated imports register');
    assert.deepEqual(r.buttons, [], 'button modules the generated imports register');
    assert.deepEqual(f.dialogs, []);
  } finally { await f.close(); }
});

test('default, ordered, empty, pre-searched, unmatched and minimal tables render what their options say', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(() => {
      const out = {};
      for (const id of ['basic', 'ordered', 'empty', 'searched', 'nomatch', 'minimal']) {
        window.init(id);
        const w = window.wrap(id);
        out[id] = { rows: window.rows(id), info: w.querySelector('.dt-info')?.textContent.trim() ?? null, search: w.querySelector('.dt-search input') ? w.querySelector('.dt-search input').value : null,
          paging: !!w.querySelector('.dt-paging'), length: !!w.querySelector('.dt-length'), sortable: !!w.querySelector('thead th.dt-orderable-asc') };
      }
      return out;
    });
    assert.deepEqual(r.basic.rows, ['Alpha|3', 'Bravo|1', 'Charlie|2', 'Delta|10'], 'DataTables sorts by the first column ascending by default');
    assert.equal(r.basic.info, 'Showing 1 to 4 of 4 entries');
    assert.ok(r.basic.paging && r.basic.length && r.basic.sortable && r.basic.search === '');
    // order: [[1,"desc"]] sorts the numeric column 10, 3, 2, 1 and pageLength 2 shows the first two; lengthChange:false removes the selector
    assert.deepEqual(r.ordered.rows, ['Delta|10', 'Alpha|3']);
    assert.equal(r.ordered.info, 'Showing 1 to 2 of 4 entries');
    assert.equal(r.ordered.length, false);
    assert.equal(r.ordered.paging, true);
    assert.deepEqual(r.empty.rows, ['No data available in table']);
    assert.equal(r.empty.info, 'Showing 0 to 0 of 0 entries');
    assert.deepEqual(r.searched.rows, ['Bravo|1']);
    assert.equal(r.searched.search, 'Bravo', 'the configured search term must be in the search box');
    assert.match(r.searched.info, /filtered from 4 total entries/);
    assert.deepEqual(r.nomatch.rows, ['No matching records found']);
    assert.deepEqual(r.minimal.rows, ['Alpha|3', 'Bravo|1', 'Charlie|2', 'Delta|10']);
    assert.deepEqual([r.minimal.info, r.minimal.search, r.minimal.paging, r.minimal.sortable], [null, null, false, false], 'searching, paging, info and ordering false remove their controls');
    assert.deepEqual(f.pageErrors, []);
    assert.deepEqual(f.consoleErrors, []);
    assert.deepEqual(f.dialogs, []);
  } finally { await f.close(); }
});

test('column options: a column configured by target applies to that column', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(() => {
      window.init('columns');
      return { headers: [...document.querySelectorAll('#columns thead th')].filter((h) => h.offsetParent !== null).map((h) => h.textContent.trim()),
        orderable: [...document.querySelectorAll('#columns thead th')].map((h) => h.classList.contains('dt-orderable-asc')), options: window.tableOptions.columns };
    });
    // the model targets column 1 (Score) with visible=false and column 0 (Name) with orderable=false
    assert.deepEqual(r.headers, ['Name'], 'column 1 must be hidden and column 0 kept: ' + JSON.stringify(r));
    assert.deepEqual(r.orderable.filter((o, i) => i === 0), [false], 'column 0 must not be orderable');
  } finally { await f.close(); }
});

test('selecting rows fires select and deselect and the select options reach the extension', async () => {
  const f = await loaded();
  try {
    await f.page.evaluate(() => {
      const t = window.init('selectable');
      window.events = [];
      t.on('select', (e, dt, type, idx) => window.events.push('select:' + type + ':' + idx.join()));
      t.on('deselect', (e, dt, type, idx) => window.events.push('deselect:' + type + ':' + idx.join()));
    });
    await f.page.locator('#selectable tbody tr').nth(0).click();
    await f.page.locator('#selectable tbody tr').nth(2).click();
    assert.equal(await f.page.locator('#selectable tbody tr.selected').count(), 2, 'multi style keeps both rows selected');
    await f.page.locator('#selectable tbody tr').nth(0).click();
    const r = await f.page.evaluate(() => ({ events: window.events, selected: window.tables.selectable.rows({ selected: true }).count(), style: window.tables.selectable.init().select.style }));
    assert.deepEqual(r.events, ['select:row:0', 'select:row:2', 'deselect:row:0']);
    assert.equal(r.selected, 1);
    assert.equal(r.style, 'multi');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('buttons from the options are rendered with their label and class', async () => {
  const f = await loaded();
  try {
    await f.page.evaluate(() => window.init('buttons'));
    const buttons = await f.page.evaluate(() => [...window.wrap('buttons').querySelectorAll('.dt-buttons button')].map((b) => ({ text: b.textContent.trim(), cls: b.className })));
    assert.deepEqual(buttons.map((b) => b.text), ['Copy', 'CSV']);
    assert.ok(buttons[1].cls.includes('custom-csv'), 'the class from the option: ' + buttons[1].cls);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('sorting, searching, paging and data changes after the first render', async () => {
  const f = await loaded();
  try {
    await f.page.evaluate(() => window.init('basic'));
    // DataTables redraws after a sort click asynchronously
    const scoresAre = (expected) => f.page.waitForFunction((e) => JSON.stringify(window.rows('basic').map((x) => x.split('|')[1])) === JSON.stringify(e), expected, { timeout: 3000 });
    await f.page.locator('#basic thead th').nth(1).click();
    await scoresAre(['1', '2', '3', '10']); // a click on the Score header sorts numerically ascending
    await f.page.locator('#basic thead th').nth(1).click();
    await scoresAre(['10', '3', '2', '1']);
    await f.page.locator('#basic').locator('xpath=ancestor::div[contains(@class,"dt-container")]//div[contains(@class,"dt-search")]/input').fill('ar');
    await f.page.waitForFunction(() => JSON.stringify(window.rows('basic')) === '["Charlie|2"]', undefined, { timeout: 3000 }); // the search filters rows
    await f.page.locator('#basic').locator('xpath=ancestor::div[contains(@class,"dt-container")]//div[contains(@class,"dt-search")]/input').fill('');
    await f.page.waitForFunction(() => window.rows('basic').length === 4, undefined, { timeout: 3000 });
    const r = await f.page.evaluate(() => {
      const t = window.tables.basic; const out = {};
      t.page.len(2).draw(); out.page1 = window.rows('basic'); t.page('next').draw('page'); out.page2 = window.rows('basic'); out.pages = t.page.info().pages;
      t.page.len(10).draw();
      t.row.add(['Echo', '7']).draw(); out.afterAdd = window.rows('basic').length;
      t.rows().remove().draw(); out.afterClear = window.rows('basic');
      return out;
    });
    assert.equal(r.pages, 2);
    assert.equal(r.page1.length, 2);
    assert.equal(r.page2.length, 2);
    assert.equal(r.afterAdd, 5);
    assert.deepEqual(r.afterClear, ['No data available in table']);
    assert.deepEqual(f.pageErrors, []);
    assert.deepEqual(f.dialogs, []);
  } finally { await f.close(); }
});

test('repeated initialisation fails loudly, destroy restores the markup and the table can be created again', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(() => {
      const out = {};
      const original = document.getElementById('basic').outerHTML.replace(/\s+/g, ' ');
      const t = window.init('basic');
      out.wrapped = !!window.wrap('basic');
      try { window.init('basic'); out.second = 'accepted'; } catch (e) { out.second = e.message; }
      out.stillOne = document.querySelectorAll('.dt-container').length;
      t.destroy();
      out.afterDestroy = { wrapper: !!window.wrap('basic'), isDataTable: DataTable.isDataTable('#basic'), rows: document.querySelectorAll('#basic tbody tr').length };
      window.init('basic');
      out.recreated = { wrapper: !!window.wrap('basic'), isDataTable: DataTable.isDataTable('#basic'), rows: window.rows('basic').length };
      return out;
    });
    assert.equal(r.wrapped, true);
    assert.match(r.second, /Cannot reinitialise DataTable/);
    assert.equal(r.stillOne, 1, 'the failed second initialisation must not add a second wrapper');
    assert.deepEqual(r.afterDestroy, { wrapper: false, isDataTable: false, rows: 4 });
    assert.deepEqual(r.recreated, { wrapper: true, isDataTable: true, rows: 4 });
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('malformed options are reported or ignored by DataTables, never a half drawn table', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(() => {
      const out = {};
      try { window.init('basic', (o) => { o.order = [[9, 'asc']]; }); out.badOrder = window.rows('basic'); } catch (e) { out.badOrder = e.message; }
      try { window.init('minimal', (o) => { o.columns = [{ title: 'only one column' }]; }); out.badColumns = 'accepted'; } catch (e) { out.badColumns = e.message; }
      return out;
    });
    assert.ok(Array.isArray(r.badOrder) ? r.badOrder.length === 4 : typeof r.badOrder === 'string', 'an order on a column that does not exist is either reported or ignored, never a half drawn table: ' + JSON.stringify(r.badOrder));
    assert.notEqual(r.badColumns, 'accepted', 'fewer column definitions than columns');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('without the DataTables theme script the generated imports fail loudly (regression guard)', async () => {
  const f = await open('datatables-tables', {
    extraRoutes: { '/node_modules/datatables.net-dt/js/dataTables.dataTables.mjs': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    await f.page.waitForTimeout(1500);
    assert.equal(await f.page.evaluate(() => window.dataTablesReady === true), false, 'the module must not run');
    assert.ok(f.failedRequests.some((x) => x.includes('dataTables.dataTables.mjs')), 'the missing module must show up as a failed request');
    assert.ok(f.pageErrors.length + f.consoleErrors.length > 0);
  } finally { await f.close(); }
});
