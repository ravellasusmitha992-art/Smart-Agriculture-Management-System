const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/farmer-search.js');

function setup(names) {
  const rows = names.map(name => ({
    hidden: false,
    querySelector(selector) {
      return selector === 'td' ? {textContent: name} : null;
    }
  }));
  const listeners = {};
  const searchInput = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; },
    focus() { this.focused = true; }
  };
  const clearSearchButton = {
    disabled: false,
    addEventListener(name, listener) { listeners[`clear-${name}`] = listener; }
  };
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(searchInput, tableBody, emptyMessage, clearSearchButton);

  return {
    rows,
    searchInput,
    clearSearchButton,
    emptyMessage,
    search(value) {
      searchInput.value = value;
      listeners.input();
    },
    clearSearch() {
      listeners['clear-click']();
    }
  };
}

test('searches an exact farmer name', () => {
  const {rows, search, emptyMessage} = setup(['Asha Devi', 'Ravi Kumar', 'Meera Patel']);

  search('Asha Devi');

  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  assert.equal(emptyMessage.hidden, true);
});

test('searches partial farmer names', () => {
  const {rows, search} = setup(['Asha Devi', 'Ravi Kumar', 'Meera Patel']);

  search('Kum');

  assert.deepEqual(rows.map(row => !row.hidden), [false, true, false]);
});

test('searches farmer names case-insensitively', () => {
  const {rows, search} = setup(['Asha Devi', 'Ravi Kumar']);

  search('aShA');

  assert.deepEqual(rows.map(row => !row.hidden), [true, false]);
});

test('clears the search and restores all farmer records', () => {
  const {rows, search, clearSearch, searchInput, clearSearchButton} = setup(['Asha Devi', 'Ravi Kumar']);

  search('Ravi');
  assert.deepEqual(rows.map(row => !row.hidden), [false, true]);
  assert.equal(clearSearchButton.disabled, false);

  clearSearch();

  assert.equal(searchInput.value, '');
  assert.equal(searchInput.focused, true);
  assert.equal(clearSearchButton.disabled, true);
  assert.deepEqual(rows.map(row => !row.hidden), [true, true]);
});

test('shows a helpful message when no farmer name matches', () => {
  const {rows, search, emptyMessage} = setup(['Asha Devi']);

  search('Ravi');

  assert.equal(rows[0].hidden, true);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No farmers match "Ravi".');
});

test('handles an empty farmer list gracefully', () => {
  const {rows, search, clearSearchButton, emptyMessage} = setup([]);

  assert.equal(rows.length, 0);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No farmer records are available.');
  search('Asha');
  assert.equal(emptyMessage.textContent, 'No farmer records are available.');
  assert.equal(clearSearchButton.disabled, false);
});
