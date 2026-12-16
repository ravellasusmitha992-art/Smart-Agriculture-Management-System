const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {attach} = require('../../main/resources/static/form-submit-guard.js');

function createButton(label, form, attributes) {
  const attrs = new Map(Object.entries(attributes || {}));
  return {
    tagName: 'BUTTON',
    type: 'submit',
    form,
    disabled: false,
    textContent: label,
    getAttribute(name) { return attrs.has(name) ? attrs.get(name) : null; },
    setAttribute(name, value) { attrs.set(name, value); },
    removeAttribute(name) { attrs.delete(name); }
  };
}

function createForm({action = '/save', method = 'post', valid = true, label = 'Save', ariaBusy = null, ariaLabel = null} = {}) {
  const attrs = new Map();
  if (ariaBusy !== null) attrs.set('aria-busy', ariaBusy);
  const form = {
    tagName: 'FORM',
    method,
    action,
    checkValidity: () => valid,
    getAttribute(name) { return attrs.has(name) ? attrs.get(name) : null; },
    setAttribute(name, value) { attrs.set(name, value); },
    removeAttribute(name) { attrs.delete(name); },
    querySelector() { return this.button; }
  };
  form.button = createButton(label, form, ariaLabel === null ? {} : {'aria-label': ariaLabel});
  return form;
}

function createHarness() {
  let submitListener;
  let pageShowListener;
  const document = {
    addEventListener(name, listener) {
      if (name === 'submit') submitListener = listener;
    },
    defaultView: {
      addEventListener(name, listener) {
        if (name === 'pageshow') pageShowListener = listener;
      }
    }
  };
  attach(document);

  return {
    submit(form, submitter = form.button, alreadyPrevented = false) {
      const event = {
        target: form,
        submitter,
        defaultPrevented: alreadyPrevented,
        propagationStopped: false,
        preventDefault() { this.defaultPrevented = true; },
        stopPropagation() { this.propagationStopped = true; }
      };
      submitListener(event);
      return event;
    },
    restorePage() { pageShowListener(); }
  };
}

test('valid submission disables and labels only the activated submit button', () => {
  const harness = createHarness();
  const form = createForm({label: 'Save farmer'});
  const otherButton = createButton('Save and add another', form);
  const event = harness.submit(form, form.button);

  assert.equal(event.defaultPrevented, false);
  assert.equal(form.button.disabled, true);
  assert.equal(form.button.textContent, 'Submitting...');
  assert.equal(otherButton.disabled, false);
  assert.equal(otherButton.textContent, 'Save and add another');
  assert.equal(form.getAttribute('aria-busy'), 'true');
});

test('blocks a repeated submission from the same form', () => {
  const harness = createHarness();
  const form = createForm();

  harness.submit(form);
  const repeated = harness.submit(form);

  assert.equal(repeated.defaultPrevented, true);
  assert.equal(repeated.propagationStopped, true);
  assert.equal(form.button.disabled, true);
});

test('invalid or already-cancelled submissions leave the form usable', () => {
  const harness = createHarness();
  const invalidForm = createForm({valid: false, label: 'Save task'});
  const cancelledForm = createForm({label: 'Adjust stock'});

  harness.submit(invalidForm);
  harness.submit(cancelledForm, cancelledForm.button, true);

  assert.equal(invalidForm.button.disabled, false);
  assert.equal(invalidForm.button.textContent, 'Save task');
  assert.equal(cancelledForm.button.disabled, false);
  assert.equal(cancelledForm.button.textContent, 'Adjust stock');
  assert.equal(invalidForm.getAttribute('aria-busy'), null);
});

test('independent forms keep separate submission state and restore on pageshow', () => {
  const harness = createHarness();
  const farmerForm = createForm({label: 'Save farmer', ariaLabel: 'Save farmer profile', ariaBusy: 'false'});
  const inventoryForm = createForm({label: 'Save item'});

  harness.submit(farmerForm);
  harness.submit(inventoryForm);

  assert.equal(farmerForm.button.disabled, true);
  assert.equal(inventoryForm.button.disabled, true);
  assert.equal(farmerForm.button.getAttribute('aria-label'), 'Submitting...');
  harness.restorePage();

  assert.equal(farmerForm.button.disabled, false);
  assert.equal(farmerForm.button.textContent, 'Save farmer');
  assert.equal(farmerForm.button.getAttribute('aria-label'), 'Save farmer profile');
  assert.equal(farmerForm.getAttribute('aria-busy'), 'false');
  assert.equal(inventoryForm.button.disabled, false);
  assert.equal(inventoryForm.button.textContent, 'Save item');
  assert.equal(inventoryForm.getAttribute('aria-busy'), null);
});

test('allows normal POST navigation and leaves GET and authentication forms untouched', () => {
  const harness = createHarness();
  const saleForm = createForm({action: '/sales', label: 'Save sale'});
  const filterForm = createForm({action: '/sales', method: 'get', label: 'Filter'});
  const logoutForm = createForm({action: '/logout', label: 'Sign out'});

  const saleEvent = harness.submit(saleForm);
  harness.submit(filterForm);
  harness.submit(logoutForm);

  assert.equal(saleEvent.defaultPrevented, false);
  assert.equal(saleForm.button.disabled, true);
  assert.equal(saleForm.action, '/sales');
  assert.equal(saleForm.method, 'post');
  assert.equal(filterForm.button.disabled, false);
  assert.equal(logoutForm.button.disabled, false);
});

test('loads the guard on pages with record and transaction forms', () => {
  const writeTemplates = [
    'crops.html', 'equipment.html', 'expenses.html', 'farmers.html',
    'field-activities.html', 'fields.html', 'harvests.html', 'inventory.html',
    'irrigation.html', 'maintenance.html', 'planting-plans.html', 'sale-edit.html',
    'sales.html', 'soil-observations.html', 'stock-movements.html', 'tasks.html'
  ];

  for (const template of writeTemplates) {
    const content = fs.readFileSync(path.join(__dirname, '../../main/resources/templates', template), 'utf8');
    assert.match(content, /form-submit-guard\.js/, `${template} should guard its write forms`);
  }
});
