const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/crop-status-filter.js');

function setup(crops) {
  const rows = crops.map(crop => {
    const data = typeof crop === 'string' ? {status: crop} : crop;
    return {
      dataset: data,
      hidden: false,
      querySelector(selector) {
        return selector === 'td' ? {textContent: data.name || ''} : null;
      }
    };
  });
  const listeners = {};
  const filter = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; }
  };
  const seasonFilter = {
    value: '',
    addEventListener(name, listener) { listeners[`season-${name}`] = listener; }
  };
  const searchInput = {
    value: '',
    addEventListener(name, listener) { listeners[`search-${name}`] = listener; },
    focus() { this.focused = true; }
  };
  const clearSearchButton = {
    disabled: false,
    addEventListener(name, listener) { listeners[`clear-${name}`] = listener; }
  };
  const cropCounts = ['Planned', 'Growing', 'Harvested'].map(status => ({
    dataset: {cropCount: status},
    textContent: '0'
  }));
  const tableBody = {querySelectorAll: selector => selector === '[data-status]' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage, seasonFilter, cropCounts, searchInput, clearSearchButton);
  return {
    rows,
    emptyMessage,
    cropCounts,
    searchInput,
    clearSearchButton,
    select(status) {
      filter.value = status;
      listeners.change();
    },
    selectSeason(season) {
      seasonFilter.value = season;
      listeners['season-change']();
    },
    search(value) {
      searchInput.value = value;
      listeners['search-input']();
    },
    clearSearch() {
      listeners['clear-click']();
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

test('searches exact and partial crop names case-insensitively', () => {
  const {rows, search, emptyMessage} = setup([
    {name: 'Tomato', status: 'Growing', season: 'Kharif'},
    {name: 'Sweet Potato', status: 'Planned', season: 'Rabi'},
    {name: 'Corn', status: 'Harvested', season: 'Summer'}
  ]);

  search('Tomato');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  search('pot');
  assert.deepEqual(rows.map(row => !row.hidden), [false, true, false]);
  search('CORN');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, true]);
  assert.equal(emptyMessage.hidden, true);
});

test('clears the search and restores rows matching the other active filters', () => {
  const {rows, select, selectSeason, search, clearSearch, searchInput, clearSearchButton} = setup([
    {name: 'Tomato', status: 'Growing', season: 'Kharif'},
    {name: 'Potato', status: 'Growing', season: 'Rabi'},
    {name: 'Corn', status: 'Planned', season: 'Kharif'}
  ]);

  select('Growing');
  selectSeason('Kharif');
  search('Tomato');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  assert.equal(clearSearchButton.disabled, false);

  clearSearch();

  assert.equal(searchInput.value, '');
  assert.equal(searchInput.focused, true);
  assert.equal(clearSearchButton.disabled, true);
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
});

test('shows a helpful empty state when no crop name matches the search', () => {
  const {rows, search, emptyMessage} = setup([
    {name: 'Tomato', status: 'Growing', season: 'Kharif'}
  ]);

  search('Carrot');

  assert.equal(rows[0].hidden, true);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No crops match crop name "Carrot".');
});

test('combines search, season and status without changing all-record status counts', () => {
  const {rows, select, selectSeason, search, cropCounts} = setup([
    {name: 'Tomato', status: 'Growing', season: 'Kharif'},
    {name: 'Tomato Cherry', status: 'Planned', season: 'Kharif'},
    {name: 'Tomato', status: 'Growing', season: 'Rabi'},
    {name: 'Potato', status: 'Growing', season: 'Kharif'},
    {name: 'Corn', status: 'Harvested', season: 'Summer'}
  ]);
  const allCounts = ['1', '3', '1'];

  search('tomato');
  selectSeason('Kharif');
  select('Growing');

  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false, false, false]);
  assert.deepEqual(cropCounts.map(count => count.textContent), allCounts);
});
