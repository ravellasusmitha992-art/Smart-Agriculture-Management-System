const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/crop-status-filter.js');

function setup(crops) {
  const rows = crops.map(crop => ({
    dataset: typeof crop === 'string' ? {status: crop} : crop,
    hidden: false
  }));
  const listeners = {};
  const filter = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; }
  };
  const seasonFilter = {
    value: '',
    addEventListener(name, listener) { listeners[`season-${name}`] = listener; }
  };
  const cropCounts = ['Planned', 'Growing', 'Harvested'].map(status => ({
    dataset: {cropCount: status},
    textContent: '0'
  }));
  const tableBody = {querySelectorAll: selector => selector === '[data-status]' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage, seasonFilter, cropCounts);
  return {
    rows,
    emptyMessage,
    cropCounts,
    select(status) {
      filter.value = status;
      listeners.change();
    },
    selectSeason(season) {
      seasonFilter.value = season;
      listeners['season-change']();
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
  const {rows, select, selectSeason, emptyMessage, cropCounts} = setup([]);

  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No crop records are available.');
  assert.deepEqual(cropCounts.map(count => count.textContent), ['0', '0', '0']);
  select('Growing');
  selectSeason('Summer');
  assert.equal(emptyMessage.textContent, 'No crop records are available.');
  selectSeason('');
  select('');
  assert.equal(rows.length, 0);
  assert.equal(emptyMessage.hidden, false);
});

test('filters each season and All Seasons preserves the selected status', () => {
  const crops = [
    {status: 'Growing', season: 'Kharif'},
    {status: 'Planned', season: 'Kharif'},
    {status: 'Growing', season: 'Rabi'},
    {status: 'Growing', season: 'Summer'}
  ];
  const {rows, select, selectSeason, emptyMessage} = setup(crops);

  for (const season of ['Kharif', 'Rabi', 'Summer']) {
    selectSeason(season);
    const visibleRows = rows.filter(row => !row.hidden);
    assert.ok(visibleRows.length > 0);
    assert.ok(visibleRows.every(row => row.dataset.season === season));
  }

  select('Growing');
  selectSeason('Kharif');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false, false]);

  selectSeason('');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, true, true]);
  assert.equal(emptyMessage.hidden, true);
});

test('shows a combined empty-state message when season and status do not match', () => {
  const {rows, select, selectSeason, emptyMessage} = setup([
    {status: 'Planned', season: 'Kharif'}
  ]);

  select('Growing');
  selectSeason('Kharif');

  assert.equal(rows[0].hidden, true);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No crops match the season "Kharif" and status "Growing".');
});

test('counts all rendered crops by status independently of active filters', () => {
  const {cropCounts, select, selectSeason} = setup([
    {status: 'Planned', season: 'Kharif'},
    {status: 'Planned', season: 'Rabi'},
    {status: 'Growing', season: 'Kharif'},
    {status: 'Growing', season: 'Summer'},
    {status: 'Harvested', season: 'Rabi'}
  ]);
  const allCounts = ['2', '2', '1'];

  assert.deepEqual(cropCounts.map(count => count.textContent), allCounts);
  select('Growing');
  selectSeason('Kharif');
  assert.deepEqual(cropCounts.map(count => count.textContent), allCounts);
});
