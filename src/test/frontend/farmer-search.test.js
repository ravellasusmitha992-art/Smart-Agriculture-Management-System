const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach, formatFarmerPhone} = require('../../main/resources/static/farmer-search.js');

function setup(farmers, clipboard = {writeText: async () => {}}) {
  const rows = farmers.map(farmer => {
    const data = typeof farmer === 'string' ? {name: farmer} : farmer;
    const copyListeners = {};
    const rawPhone = data.phone == null ? '' : String(data.phone);
    const phoneCell = {dataset: {rawPhone}, textContent: rawPhone};
    const copyButton = {
      addEventListener(name, listener) { copyListeners[name] = listener; },
      click() { return copyListeners.click(); }
    };
    return {
      hidden: false,
      copyButton,
      phoneCell,
      querySelector(selector) {
        if (selector === 'td') return {textContent: data.name};
        if (selector === '[data-farmer-phone]') return phoneCell;
        if (selector === '[data-farmer-email]') return data.email == null ? null : {textContent: data.email};
        if (selector === '[data-copy-farmer-email]') return copyButton;
        return null;
      }
    };
  });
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
  const recordCount = {textContent: ''};
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  const copyFeedback = {hidden: true, textContent: ''};
  attach(searchInput, tableBody, emptyMessage, clearSearchButton, recordCount, copyFeedback, clipboard);

  return {
    rows,
    searchInput,
    clearSearchButton,
    recordCount,
    emptyMessage,
    copyFeedback,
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
  const {rows, search, clearSearchButton, emptyMessage, recordCount} = setup([]);

  assert.equal(rows.length, 0);
  assert.equal(recordCount.textContent, '0 farmers total');
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No farmer records are available.');
  search('Asha');
  assert.equal(recordCount.textContent, 'Showing 0 of 0 farmers');
  assert.equal(emptyMessage.textContent, 'No farmer records are available.');
  assert.equal(clearSearchButton.disabled, false);
});

test('shows total records and updates the count as the search changes', () => {
  const {recordCount, search} = setup(['Asha Devi', 'Ravi Kumar', 'Meera Patel']);

  assert.equal(recordCount.textContent, '3 farmers total');

  search('Kum');
  assert.equal(recordCount.textContent, 'Showing 1 of 3 farmers');

  search('No match');
  assert.equal(recordCount.textContent, 'Showing 0 of 3 farmers');
});

test('restores the total count after clearing the search', () => {
  const {search, clearSearch, recordCount} = setup(['Asha Devi', 'Ravi Kumar']);

  search('Ravi');
  assert.equal(recordCount.textContent, 'Showing 1 of 2 farmers');

  clearSearch();

  assert.equal(recordCount.textContent, '2 farmers total');
});

test('copies the email belonging to each farmer row', async () => {
  const copiedEmails = [];
  const clipboard = {writeText: async email => copiedEmails.push(email)};
  const {rows} = setup([
    {name: 'Asha Devi', email: 'asha@example.test'},
    {name: 'Ravi Kumar', email: 'ravi@example.test'}
  ], clipboard);

  await rows[0].copyButton.click();
  await rows[1].copyButton.click();

  assert.deepEqual(copiedEmails, ['asha@example.test', 'ravi@example.test']);
});

test('shows success feedback after copying an email', async () => {
  const {rows, copyFeedback} = setup([
    {name: 'Asha Devi', email: 'asha@example.test'}
  ]);

  await rows[0].copyButton.click();

  assert.equal(copyFeedback.hidden, false);
  assert.equal(copyFeedback.textContent, 'Email copied');
});

test('shows an error message when the clipboard API fails', async () => {
  const clipboard = {writeText: async () => { throw new Error('Permission denied'); }};
  const {rows, copyFeedback} = setup([
    {name: 'Asha Devi', email: 'asha@example.test'}
  ], clipboard);

  await rows[0].copyButton.click();

  assert.equal(copyFeedback.hidden, false);
  assert.equal(copyFeedback.textContent, 'Could not copy email. Please copy it manually.');
});

test('shows a message instead of copying missing or empty email addresses', async () => {
  let writeCount = 0;
  const clipboard = {writeText: async () => { writeCount += 1; }};
  const {rows, copyFeedback} = setup([
    {name: 'Asha Devi'},
    {name: 'Ravi Kumar', email: '   '}
  ], clipboard);

  await rows[0].copyButton.click();
  assert.equal(copyFeedback.textContent, 'This farmer has no email address to copy.');
  await rows[1].copyButton.click();

  assert.equal(writeCount, 0);
  assert.equal(copyFeedback.textContent, 'This farmer has no email address to copy.');
});

test('formats seeded 10-digit farmer phones for display without changing their raw values', () => {
  const {rows} = setup([
    {name: 'Ravi Kumar', phone: '9876543210'},
    {name: 'Lakshmi Devi', phone: '9876501234'}
  ]);

  assert.deepEqual(rows.map(row => row.phoneCell.textContent), ['98765 43210', '98765 01234']);
  assert.deepEqual(rows.map(row => row.phoneCell.dataset.rawPhone), ['9876543210', '9876501234']);
});

test('handles null, empty, short and unexpected phone values safely', () => {
  assert.equal(formatFarmerPhone(null), '');
  assert.equal(formatFarmerPhone(''), '');
  assert.equal(formatFarmerPhone('123'), '123');
  assert.equal(formatFarmerPhone('+91 9876543210'), '+91 9876543210');
  assert.equal(formatFarmerPhone('98765-43210 ext 4'), '98765-43210 ext 4');
});
