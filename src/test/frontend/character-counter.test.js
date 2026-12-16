const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {attach} = require('../../main/resources/static/character-counter.js');

function createField({value = '', maxlength = '200', describedBy = ''} = {}) {
  const attributes = new Map([
    ['maxlength', maxlength],
    ['aria-describedby', describedBy]
  ]);
  const label = {
    children: [],
    appendChild(child) { this.children.push(child); }
  };
  const form = {
    children: [],
    appendChild(child) { this.children.push(child); }
  };
  const listeners = new Map();
  const field = {
    value,
    form,
    getAttribute(name) { return attributes.has(name) ? attributes.get(name) : null; },
    setAttribute(name, content) { attributes.set(name, content); },
    closest(selector) {
      if (selector === 'label') return label;
      if (selector === 'form') return form;
      return null;
    },
    addEventListener(name, listener) { listeners.set(name, listener); },
    dispatchInput() { listeners.get('input')(); }
  };
  return {field, label, form, attributes};
}

function createDocument(fields) {
  const elementsById = new Map();
  return {
    body: {children: [], appendChild(child) { this.children.push(child); }},
    querySelectorAll: selector => selector === 'input[maxlength], textarea[maxlength]'
      ? fields.filter(field => field.getAttribute('maxlength') !== null)
      : [],
    getElementById: id => elementsById.get(id) || null,
    createElement() {
      const attributes = new Map();
      const classes = new Set();
      return {
        className: '',
        textContent: '',
        id: '',
        classList: {
          toggle(name, enabled) {
            if (enabled) classes.add(name);
            else classes.delete(name);
          },
          contains: name => classes.has(name)
        },
        setAttribute(name, value) { attributes.set(name, value); },
        getAttribute(name) { return attributes.get(name) || null; },
        registerId() {
          if (this.id) elementsById.set(this.id, this);
        }
      };
    }
  };
}

function initialize(fields) {
  const document = createDocument(fields.map(item => item.field));
  const originalCreateElement = document.createElement;
  document.createElement = function (tagName) {
    const element = originalCreateElement.call(this, tagName);
    const appendChild = element.appendChild;
    element.appendChild = function (child) {
      if (!this.children) this.children = [];
      this.children.push(child);
      if (child.registerId) child.registerId();
      if (appendChild) appendChild.call(this, child);
    };
    return element;
  };
  fields.forEach(({label, form}) => {
    const appendChild = form.appendChild;
    form.appendChild = function (child) {
      this.children.push(child);
      if (child.registerId) child.registerId();
      if (appendChild) appendChild.call(this, child);
    };
  });
  attach(document);
  return document;
}

test('initializes empty and prefilled counters using each field maxlength', () => {
  const empty = createField({maxlength: '40'});
  const prefilled = createField({value: 'Seed crop', maxlength: '200'});
  initialize([empty, prefilled]);

  assert.equal(empty.label.children[0].textContent, '0 / 40 characters');
  assert.equal(prefilled.label.children[0].textContent, '9 / 200 characters');
});

test('updates the visible count immediately when text is entered or deleted', () => {
  const item = createField({maxlength: '10'});
  initialize([item]);

  item.field.value = 'Crops';
  item.field.dispatchInput();
  assert.equal(item.label.children[0].textContent, '5 / 10 characters');

  item.field.value = '';
  item.field.dispatchInput();
  assert.equal(item.label.children[0].textContent, '0 / 10 characters');
});

test('clearly marks the maximum and clears the state when text is removed', () => {
  const item = createField({value: 'abc', maxlength: '3'});
  initialize([item]);
  const counter = item.label.children[0];

  assert.equal(counter.textContent, '3 / 3 characters (maximum reached)');
  assert.equal(counter.classList.contains('is-at-limit'), true);

  item.field.value = 'ab';
  item.field.dispatchInput();
  assert.equal(counter.textContent, '2 / 3 characters');
  assert.equal(counter.classList.contains('is-at-limit'), false);
});

test('associates a polite, debounced announcement with the field', async () => {
  const item = createField({maxlength: '5', describedBy: 'field-help'});
  initialize([item]);
  const announcement = item.form.children[0];

  assert.equal(announcement.getAttribute('role'), 'status');
  assert.equal(announcement.getAttribute('aria-live'), 'polite');
  assert.equal(announcement.getAttribute('aria-atomic'), 'true');
  assert.equal(item.attributes.get('aria-describedby'), `field-help ${announcement.id}`);

  item.field.value = 'a';
  item.field.dispatchInput();
  item.field.value = 'ab';
  item.field.dispatchInput();
  assert.equal(item.label.children[0].textContent, '2 / 5 characters');
  assert.equal(announcement.textContent, '0 / 5 characters');

  await new Promise(resolve => setTimeout(resolve, 550));
  assert.equal(announcement.textContent, '2 / 5 characters');
});

test('maintains independent counters for multiple fields', () => {
  const first = createField({maxlength: '5'});
  const second = createField({maxlength: '20'});
  initialize([first, second]);

  first.field.value = 'one';
  first.field.dispatchInput();

  assert.equal(first.label.children[0].textContent, '3 / 5 characters');
  assert.equal(second.label.children[0].textContent, '0 / 20 characters');
});

test('leaves fields without maxlength unchanged', () => {
  const limited = createField({maxlength: '10'});
  const unlimited = createField({maxlength: null});
  initialize([limited, unlimited]);

  assert.equal(limited.label.children.length, 1);
  assert.equal(unlimited.label.children.length, 0);
  assert.equal(unlimited.attributes.get('aria-describedby'), '');
});

test('includes the counter script in every template with a maxlength field', () => {
  const templatesDirectory = path.join(__dirname, '../../main/resources/templates');
  const templates = fs.readdirSync(templatesDirectory).filter(file => file.endsWith('.html'));
  const limitedTemplates = templates.filter(file =>
    /maxlength\s*=/.test(fs.readFileSync(path.join(templatesDirectory, file), 'utf8'))
  );

  assert.ok(limitedTemplates.length > 0);
  limitedTemplates.forEach(file => {
    const content = fs.readFileSync(path.join(templatesDirectory, file), 'utf8');
    assert.match(content, /character-counter\.js/, `${file} should load the character counter`);
  });
});
