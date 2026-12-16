const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/crop-status-filter.js');

function setup(statuses) {
  const rows = statuses.map(status => ({dataset: {status}, hidden: false}));
  const listeners = {};
  const filter = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; }
  };
  const tableBody = {querySelectorAll: selector => selector === '[data-status]' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage);
  return {
    rows,
    emptyMessage,
    select(status) {
      filter.value = status;
      listeners.change();
    }
  };
}

test('filters planned, growing and harvested crops immediately', () => {
  const {rows, select, emptyMessage} = setup(['Planned', 'Growing', 'Harvested', 'Growing']);
  const expectedCounts = {Planned: 1, Growing: 2, Harvested: 1};

  for (const status of ['Planned', 'Growing', 'Harvested']) {
    select(status);
    const visibleRows = rows.filter(row => !row.hidden);
    assert.equal(visibleRows.length, expectedCounts[status]);
    assert.ok(visibleRows.every(row => row.dataset.status === status));
    assert.equal(emptyMessage.hidden, true);
  }
});

test('All Statuses restores every crop record', () => {
  const {rows, select, emptyMessage} = setup(['Planned', 'Growing', 'Harvested']);

  select('Growing');
  select('');

  assert.deepEqual(rows.map(row => row.hidden), [false, false, false]);
  assert.equal(emptyMessage.hidden, true);
});

test('shows a helpful message when there are no matching crops', () => {
  const {rows, select, emptyMessage} = setup(['Planned']);

  select('Harvested');

  assert.equal(rows[0].hidden, true);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No crops match the status "Harvested".');
});

test('handles an empty crop list and restores its empty-list message', () => {
  const {rows, select, emptyMessage} = setup([]);

  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No crop records are available.');
  select('Growing');
  assert.equal(emptyMessage.textContent, 'No crop records are available.');
  select('');
  assert.equal(rows.length, 0);
  assert.equal(emptyMessage.hidden, false);
});
