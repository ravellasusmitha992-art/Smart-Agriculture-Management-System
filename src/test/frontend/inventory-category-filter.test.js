const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/inventory-category-filter.js');

const categories = ['Seeds', 'Fertilizer', 'Pesticide', 'Equipment', 'Other'];

function setup(items) {
  const rows = items.map(item => {
    const data = item !== null && typeof item === 'object' ? item : item == null ? {} : {category: item};
    const dataset = {};
    if (data.category != null) dataset.category = String(data.category);
    if (data.lowStock != null) dataset.lowStock = String(data.lowStock);
    if (data.quantity != null) dataset.quantity = String(data.quantity);
    if (data.unit != null) dataset.unit = String(data.unit);
    const cells = [
      {textContent: data.itemName == null ? '' : String(data.itemName)},
      {textContent: data.category == null ? '' : String(data.category)}
    ];
    return {
      dataset,
      hidden: false,
      querySelectorAll: selector => selector === 'td' ? cells : []
    };
  });
  const listeners = {};
  const filter = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; }
  };
  const lowStockToggle = {
    checked: false,
    addEventListener(name, listener) { listeners[`low-stock-${name}`] = listener; }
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
  const summary = {
    recordCount: {textContent: ''},
    quantityTotals: {textContent: ''},
    lowStockCount: {textContent: ''}
  };
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage, lowStockToggle, searchInput, clearSearchButton, summary);

  return {
    rows,
    emptyMessage,
    summary,
    select(category) {
      filter.value = category;
      listeners.change();
    },
    toggleLowStock(checked) {
      lowStockToggle.checked = checked;
      listeners['low-stock-change']();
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

test('filters inventory rows by every available category', () => {
  const {rows, select, emptyMessage} = setup(categories);

  for (const category of categories) {
    select(category);
    assert.deepEqual(rows.map(row => !row.hidden), categories.map(itemCategory => itemCategory === category));
    assert.equal(emptyMessage.hidden, true);
  }
});

test('switches directly between selected categories', () => {
  const {rows, select} = setup(['Seeds', 'Fertilizer', 'Pesticide']);

  select('Seeds');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  select('Pesticide');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, true]);
});

test('All Categories restores every inventory row', () => {
  const {rows, select, emptyMessage} = setup(['Seeds', 'Equipment', null]);

  select('Seeds');
  select('');

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true]);
  assert.equal(emptyMessage.hidden, true);
});

test('shows a helpful message when no records match the selected category', () => {
  const {rows, select, emptyMessage} = setup(['Seeds', 'Other']);

  select('Fertilizer');

  assert.deepEqual(rows.map(row => row.hidden), [true, true]);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No inventory records match the category "Fertilizer".');
});

test('handles an empty inventory list', () => {
  const {rows, select, toggleLowStock, emptyMessage, summary} = setup([]);

  assert.equal(summary.recordCount.textContent, '0');
  assert.equal(summary.quantityTotals.textContent, 'No stock quantities recorded');
  assert.equal(summary.lowStockCount.textContent, '0');
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No inventory records are available.');
  select('Seeds');
  assert.equal(rows.length, 0);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No inventory records are available.');
  toggleLowStock(true);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No inventory records are available.');
});

test('keeps missing and empty categories visible under All Categories', () => {
  const {rows, select} = setup([null, '', 'Seeds']);

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true]);
  select('Seeds');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, true]);
  select('');
  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true]);
});

test('shows only low-stock rows when enabled and restores all rows when disabled', () => {
  const {rows, toggleLowStock} = setup([
    {category: 'Seeds', lowStock: 'true'},
    {category: 'Equipment', lowStock: 'false'},
    {category: 'Other', lowStock: 'true'}
  ]);

  toggleLowStock(true);
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, true]);

  toggleLowStock(false);
  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true]);
});

test('combines the low-stock toggle with the selected category', () => {
  const {rows, select, toggleLowStock} = setup([
    {category: 'Seeds', lowStock: 'true'},
    {category: 'Seeds', lowStock: 'false'},
    {category: 'Equipment', lowStock: 'true'}
  ]);

  select('Seeds');
  toggleLowStock(true);
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);

  select('');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, true]);
});

test('shows a combined empty-state message when both filters have no matches', () => {
  const {rows, select, toggleLowStock, emptyMessage} = setup([
    {category: 'Seeds', lowStock: 'false'},
    {category: 'Equipment', lowStock: 'true'}
  ]);

  select('Seeds');
  toggleLowStock(true);

  assert.deepEqual(rows.map(row => row.hidden), [true, true]);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No low-stock inventory records match the category "Seeds".');
});

test('shows an empty state when no low-stock records are available', () => {
  const {rows, toggleLowStock, emptyMessage} = setup([
    {category: 'Seeds', lowStock: 'false'}
  ]);

  toggleLowStock(true);

  assert.equal(rows[0].hidden, true);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No low-stock inventory records are available.');
});

test('handles missing or invalid stock flags as not low stock', () => {
  const {rows, toggleLowStock, emptyMessage} = setup([
    {category: 'Seeds'},
    {category: 'Equipment', lowStock: ''},
    {category: 'Other', lowStock: 'invalid'},
    {category: 'Fertilizer', lowStock: 'false'}
  ]);

  toggleLowStock(true);

  assert.deepEqual(rows.map(row => row.hidden), [true, true, true, true]);
  assert.equal(emptyMessage.textContent, 'No low-stock inventory records are available.');
});

test('searches exact and partial item names instantly', () => {
  const {rows, search, emptyMessage} = setup([
    {itemName: 'Urea 46%', category: 'Fertilizer'},
    {itemName: 'Wheat Seeds', category: 'Seeds'},
    {itemName: 'Sprayer', category: 'Equipment'}
  ]);

  search('Urea 46%');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  search('Wheat');
  assert.deepEqual(rows.map(row => !row.hidden), [false, true, false]);
  assert.equal(emptyMessage.hidden, true);
});

test('searches item names and categories without case sensitivity', () => {
  const {rows, search} = setup([
    {itemName: 'Urea 46%', category: 'Fertilizer'},
    {itemName: 'Wheat Seeds', category: 'Seeds'},
    {itemName: 'Sprayer', category: 'Equipment'}
  ]);

  search('UREA');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  search('fertilizer');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
});

test('clears search while preserving the category and low-stock filters', () => {
  const {rows, select, toggleLowStock, search, clearSearch} = setup([
    {itemName: 'Urea', category: 'Fertilizer', lowStock: 'true'},
    {itemName: 'DAP', category: 'Fertilizer', lowStock: 'true'},
    {itemName: 'Urea', category: 'Seeds', lowStock: 'true'}
  ]);

  select('Fertilizer');
  toggleLowStock(true);
  search('Urea');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);

  clearSearch();

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, false]);
});

test('combines search with the category filter', () => {
  const {rows, select, search} = setup([
    {itemName: 'Urea', category: 'Fertilizer'},
    {itemName: 'Urea', category: 'Other'},
    {itemName: 'DAP', category: 'Fertilizer'}
  ]);

  select('Fertilizer');
  search('Urea');

  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
});

test('combines search with the low-stock toggle', () => {
  const {rows, toggleLowStock, search} = setup([
    {itemName: 'Urea', category: 'Fertilizer', lowStock: 'true'},
    {itemName: 'Urea', category: 'Other', lowStock: 'false'},
    {itemName: 'DAP', category: 'Fertilizer', lowStock: 'true'}
  ]);

  search('Urea');
  toggleLowStock(true);

  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
});

test('shows an empty state for unmatched searches and empty inventory lists', () => {
  const noMatch = setup([{itemName: 'Urea', category: 'Fertilizer'}]);
  noMatch.search('Wheat');
  assert.equal(noMatch.emptyMessage.hidden, false);
  assert.equal(noMatch.emptyMessage.textContent, 'No inventory records match "Wheat".');

  const empty = setup([]);
  empty.search('Wheat');
  assert.equal(empty.emptyMessage.hidden, false);
  assert.equal(empty.emptyMessage.textContent, 'No inventory records are available.');
});

test('summarizes all records, compatible units, and low-stock values', () => {
  const {summary} = setup([
    {itemName: 'Urea', category: 'Fertilizer', quantity: 4, unit: 'kg', lowStock: 'true'},
    {itemName: 'DAP', category: 'Fertilizer', quantity: 6, unit: 'kg', lowStock: 'true'},
    {itemName: 'Sprayer', category: 'Equipment', quantity: 2, unit: 'bags', lowStock: 'false'}
  ]);

  assert.equal(summary.recordCount.textContent, '3');
  assert.equal(summary.quantityTotals.textContent, '2 bags, 10 kg');
  assert.equal(summary.lowStockCount.textContent, '2');
});

test('does not combine different units or infer missing and invalid quantities', () => {
  const {summary} = setup([
    {itemName: 'Missing quantity', category: 'Seeds', quantity: null, unit: 'kg'},
    {itemName: 'Missing unit', category: 'Seeds', quantity: 5, unit: ''},
    {itemName: 'Invalid quantity', category: 'Seeds', quantity: 'unknown', unit: 'kg'},
    {itemName: 'Valid stock', category: 'Seeds', quantity: 3, unit: 'bags'}
  ]);

  assert.equal(summary.recordCount.textContent, '4');
  assert.equal(summary.quantityTotals.textContent, '3 bags');
  assert.equal(summary.lowStockCount.textContent, '0');
});

test('keeps overall summary totals unchanged by all active filters', () => {
  const {select, toggleLowStock, search, summary} = setup([
    {itemName: 'Urea', category: 'Seeds', quantity: 2, unit: 'kg', lowStock: 'true'},
    {itemName: 'DAP', category: 'Fertilizer', quantity: 8, unit: 'kg', lowStock: 'false'},
    {itemName: 'Corn seed', category: 'Seeds', quantity: 3, unit: 'bags', lowStock: 'false'}
  ]);
  const overallSummary = ['3', '3 bags, 10 kg', '1'];

  assert.deepEqual([
    summary.recordCount.textContent,
    summary.quantityTotals.textContent,
    summary.lowStockCount.textContent
  ], overallSummary);

  select('Seeds');
  toggleLowStock(true);
  search('No match');

  assert.deepEqual([
    summary.recordCount.textContent,
    summary.quantityTotals.textContent,
    summary.lowStockCount.textContent
  ], overallSummary);
});
