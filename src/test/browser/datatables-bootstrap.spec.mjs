import test from 'node:test';
import assert from 'node:assert/strict';
import { open, ready, assertCleanLoad, closeBrowser } from './support.mjs';

test.after(closeBrowser);

test('the Bootstrap theme import block, which is the component default, loads and renders an ordered table with the Bootstrap 5 classes', async () => {
  const f = await open('datatables-bootstrap');
  try {
    await ready(f);
    const r = await f.page.evaluate(() => {
      DataTable.ext.errMode = 'throw';
      const t = new DataTable('#bootstrap', { ...window.tableOptions.bootstrap });
      const wrap = document.getElementById('bootstrap').closest('.dt-container');
      return { version: DataTable.version, rows: [...document.querySelectorAll('#bootstrap tbody tr')].map((r) => r.textContent.replace(/\s+/g, '')),
        container: wrap.className, searchInput: wrap.querySelector('.dt-search input')?.className, order: t.order() };
    });
    assert.equal(r.version, '2.3.8');
    assert.deepEqual(r.rows, ['Delta10', 'Alpha3', 'Charlie2', 'Bravo1'], 'order [[1,"desc"]]');
    assert.deepEqual(r.order, [[1, 'desc']]);
    assert.match(r.container, /dt-bootstrap5/, 'the bs5 build styles the container');
    assert.match(r.searchInput, /form-control/);
    assert.deepEqual(f.pageErrors, []);
    assert.deepEqual(f.consoleErrors, []);
    assert.deepEqual(f.dialogs, []);
  } finally { await f.close(); }
});
