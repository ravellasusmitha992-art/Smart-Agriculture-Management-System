const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach, compareValues} = require('../../main/resources/static/table-column-sort.js');
const {attach: attachInventoryFilter} = require('../../main/resources/static/inventory-category-filter.js');

function createElement(tagName) {
  const attributes = new Map();
  const listeners = new Map();
  const element = {
    tagName,
    childNodes: [],
    dataset: {},
    parentNode: null,
    className: '',
    type: '',
    appendChild(child) {
      if (child.parentNode && child.parentNode.removeChild) child.parentNode.removeChild(child);
      this.childNodes.push(child);
      child.parentNode = this;
      return child;
    },
    removeChild(child) {
      const index = this.childNodes.indexOf(child);
      if (index >= 0) this.childNodes.splice(index, 1);
      child.parentNode = null;
      return child;
    },
    get firstChild() { return this.childNodes[0] || null; },
    get textContent() {
      return this.childNodes.map(child => child.textContent || '').join('');
    },
    set textContent(value) {
      this.childNodes.forEach(child => { child.parentNode = null; });
      this.childNodes = [{textContent: String(value), parentNode: this}];
    },
    setAttribute(name, value) { attributes.set(name, String(value)); },
    getAttribute(name) { return attributes.has(name) ? attributes.get(name) : null; },
    addEventListener(name, listener) { listeners.set(name, listener); },
    dispatch(name) {
      const listener = listeners.get(name);
      if (listener) listener({currentTarget: this});
    },
    click() { this.dispatch('click'); },
    querySelector(selector) {
      if (selector === 'button') return this.childNodes.find(child => child.tagName === 'button') || null;
      return null;
    },
    querySelectorAll(selector) { return selector === 'td' ? this.cells || [] : []; }
  };
  return element;
}

function createTable(headers, rowValues) {
  const document = {createElement};
  const headerCells = headers.map(label => {
    const header = createElement('th');
    header.appendChild({textContent: label, parentNode: null});
    return header;
  });
  const body = createElement('tbody');
  body.rows = [];
  body.querySelectorAll = selector => selector === 'tr' ? body.rows : [];
  body.appendChild = function (row) {
    if (row.parentNode && row.parentNode.removeChild) row.parentNode.removeChild(row);
    this.rows.push(row);
    row.parentNode = this;
    return row;
  };
  body.removeChild = function (row) {
    const index = this.rows.indexOf(row);
    if (index >= 0) this.rows.splice(index, 1);
    row.parentNode = null;
    return row;
  };

  const rows = rowValues.map(values => {
    const row = createElement('tr');
    row.hidden = false;
    row.cells = values.map(value => {
      const cell = createElement('td');
      cell.textContent = value == null ? '' : String(value);
      cell.querySelector = () => null;
      cell.colSpan = 1;
      return cell;
    });
    row.cells.forEach(cell => { cell.parentNode = row; });
    return row;
  });
  rows.forEach(row => body.appendChild(row));

  const table = createElement('table');
  table.ownerDocument = document;
  table.dataset = {};
  table.tBodies = [body];
  table.querySelectorAll = selector => selector === 'thead th' ? headerCells : [];
  return {table, body, headers: headerCells, rows};
}

function columnValues(body, index) {
  return body.rows.map(row => row.cells[index] ? row.cells[index].textContent : '');
}

function createControl(value = '') {
  const listeners = new Map();
  return {
    value,
    checked: false,
    disabled: false,
    addEventListener(name, listener) { listeners.set(name, listener); },
    dispatch(name) {
      const listener = listeners.get(name);
      if (listener) listener();
    },
    focus() { this.focused = true; }
  };
}

test('sorts text naturally and toggles ascending and descending accessibly', () => {
  const {table, body, headers} = createTable(['Name', 'Action'], [
    ['Farm 10', 'Delete'],
    ['farm 2', 'Edit'],
    ['Orchard', 'Delete']
  ]);
  attach(table);

  const nameButton = headers[0].querySelector('button');
  assert.ok(nameButton);
  assert.equal(nameButton.type, 'button');
  assert.equal(headers[1].querySelector('button'), null);
  assert.equal(headers[0].getAttribute('aria-sort'), 'none');

  nameButton.click();
  assert.deepEqual(columnValues(body, 0), ['farm 2', 'Farm 10', 'Orchard']);
  assert.equal(headers[0].getAttribute('aria-sort'), 'ascending');
  assert.equal(nameButton.getAttribute('aria-label'),
    'Sorted by Name ascending; activate to sort descending');

  nameButton.click();
  assert.deepEqual(columnValues(body, 0), ['Orchard', 'Farm 10', 'farm 2']);
  assert.equal(headers[0].getAttribute('aria-sort'), 'descending');
  assert.match(nameButton.getAttribute('aria-label'), /sort descending|sort ascending/i);
});

test('sorts numeric values by magnitude, including formatted quantities', () => {
  const {table, body, headers} = createTable(['Available quantity'], [
    ['10 kg'],
    ['1,200 kg'],
    ['2 kg']
  ]);
  attach(table);

  headers[0].querySelector('button').click();

  assert.deepEqual(columnValues(body, 0), ['2 kg', '10 kg', '1,200 kg']);
  headers[0].querySelector('button').click();
  assert.deepEqual(columnValues(body, 0), ['1,200 kg', '10 kg', '2 kg']);
});

test('sorts ISO dates chronologically', () => {
  const {table, body, headers} = createTable(['Date'], [
    ['2025-02-01'],
    ['2024-12-31'],
    ['2025-01-15']
  ]);
  attach(table);

  headers[0].querySelector('button').click();

  assert.deepEqual(columnValues(body, 0), ['2024-12-31', '2025-01-15', '2025-02-01']);
  headers[0].querySelector('button').click();
  assert.deepEqual(columnValues(body, 0), ['2025-02-01', '2025-01-15', '2024-12-31']);
});

test('keeps empty values last in both directions and safely compares invalid values', () => {
  const {table, body, headers} = createTable(['Amount'], [
    [''],
    ['10'],
    ['2']
  ]);
  attach(table);
  const button = headers[0].querySelector('button');

  button.click();
  assert.deepEqual(columnValues(body, 0), ['2', '10', '']);
  button.click();
  assert.deepEqual(columnValues(body, 0), ['10', '2', '']);
  assert.doesNotThrow(() => compareValues('not a date', '2025-02-30'));
  assert.equal(Number.isFinite(compareValues('not a date', '2025-02-30')), true);
});

test('sorting preserves inventory filters, search, row content, and overall counts', () => {
  const {table, body, headers} = createTable(
    ['Item', 'Category', 'Quantity', 'Action'],
    [
      ['Zucchini', 'Vegetable', '7 kg', 'Delete'],
      ['Apple', 'Fruit', '3 kg', 'Delete'],
      ['Pear', 'Fruit', '5 kg', 'Delete']
    ]
  );
  body.rows.forEach((row, index) => {
    row.dataset.category = row.cells[1].textContent;
    row.dataset.lowStock = index === 1 ? 'true' : 'false';
    row.dataset.quantity = row.cells[2].textContent.split(' ')[0];
    row.dataset.unit = 'kg';
  });
  const categoryFilter = createControl();
  const lowStockToggle = createControl();
  const searchInput = createControl();
  const clearSearchButton = createControl();
  const emptyMessage = {hidden: true, textContent: ''};
  const summary = {
    recordCount: {textContent: ''},
    quantityTotals: {textContent: ''},
    lowStockCount: {textContent: ''}
  };

  attachInventoryFilter(categoryFilter, body, emptyMessage, lowStockToggle,
    searchInput, clearSearchButton, summary);
  attach(table);
  headers[0].querySelector('button').click();

  categoryFilter.value = 'Fruit';
  categoryFilter.dispatch('change');
  searchInput.value = 'pear';
  searchInput.dispatch('input');

  assert.deepEqual(body.rows.map(row => row.hidden), [true, false, true]);
  assert.equal(summary.recordCount.textContent, '3');
  assert.equal(summary.quantityTotals.textContent, '15 kg');
  assert.equal(body.rows[1].cells[3].textContent, 'Delete');

  searchInput.value = '';
  searchInput.dispatch('input');
  assert.deepEqual(body.rows.map(row => row.hidden), [false, false, true]);
});

test('includes the sorting script in every data-table template', () => {
  const templatesDirectory = require('node:path').join(__dirname, '../../main/resources/templates');
  const templates = require('node:fs').readdirSync(templatesDirectory).filter(file => file.endsWith('.html'));
  const tableTemplates = templates.filter(file =>
    /<table\b/.test(require('node:fs').readFileSync(require('node:path').join(templatesDirectory, file), 'utf8'))
  );

  assert.ok(tableTemplates.length > 0);
  tableTemplates.forEach(file => {
    const content = require('node:fs').readFileSync(require('node:path').join(templatesDirectory, file), 'utf8');
    assert.match(content, /table-column-sort\.js/, `${file} should load the table sorter`);
  });
});
