const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/inventory-category-filter.js');

const categories = ['Seeds', 'Fertilizer', 'Pesticide', 'Equipment', 'Other'];

function setup(itemCategories) {
  const rows = itemCategories.map(category => ({
    dataset: category == null ? {} : {category},
    hidden: false
  }));
  const listeners = {};
  const filter = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; }
  };
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage);

  return {
    rows,
    emptyMessage,
    select(category) {
      filter.value = category;
      listeners.change();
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
  const {rows, select, emptyMessage} = setup([]);

  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No inventory records are available.');
  select('Seeds');
  assert.equal(rows.length, 0);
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
