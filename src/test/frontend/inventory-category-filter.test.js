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
    return {
      dataset,
      hidden: false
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
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage, lowStockToggle);

  return {
    rows,
    emptyMessage,
    select(category) {
      filter.value = category;
      listeners.change();
    },
    toggleLowStock(checked) {
      lowStockToggle.checked = checked;
      listeners['low-stock-change']();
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
  const {rows, select, toggleLowStock, emptyMessage} = setup([]);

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
