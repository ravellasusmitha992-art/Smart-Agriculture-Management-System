const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {attach} = require('../../main/resources/static/delete-confirmation.js');

function createHarness() {
  const documentListeners = {};
  const elementListeners = new Map();
  const dialog = {
    open: false,
    addEventListener(name, listener) {
      elementListeners.set(`dialog:${name}`, listener);
    },
    showModal() { this.open = true; },
    close() {
      if (!this.open) return;
      this.open = false;
      const listener = elementListeners.get('dialog:close');
      if (listener) listener();
    }
  };
  const message = {textContent: ''};
  const cancelButton = {addEventListener(name, listener) { elementListeners.set(`cancel:${name}`, listener); }};
  const confirmButton = {addEventListener(name, listener) { elementListeners.set(`confirm:${name}`, listener); }};
  const document = {
    activeElement: null,
    querySelector(selector) {
      return ({
        '[data-delete-confirmation]': dialog,
        '[data-delete-confirmation-message]': message,
        '[data-delete-cancel]': cancelButton,
        '[data-delete-confirm]': confirmButton
      })[selector] || null;
    },
    addEventListener(name, listener) { documentListeners[name] = listener; },
    contains: () => true
  };
  attach(document);

  function submit(form, submitter) {
    const event = {
      target: form,
      submitter,
      defaultPrevented: false,
      propagationStopped: false,
      preventDefault() { this.defaultPrevented = true; },
      stopPropagation() { this.propagationStopped = true; }
    };
    documentListeners.submit(event);
    if (!event.defaultPrevented) form.deleteCount += 1;
    return event;
  }

  return {
    dialog,
    message,
    submit,
    cancel() { elementListeners.get('cancel:click')({preventDefault() {}, stopPropagation() {}}); },
    confirm() { elementListeners.get('confirm:click')({preventDefault() {}, stopPropagation() {}}); },
    escape() {
      const cancel = elementListeners.get('dialog:cancel');
      cancel();
      dialog.open = false;
      const close = elementListeners.get('dialog:close');
      if (close) close();
    }
  };
}

function createDeleteForm(name, harness) {
  const form = {
    dataset: {deleteName: name},
    action: '/tasks/delete/1',
    method: 'post',
    deleteCount: 0,
    requestSubmitCount: 0,
    matches(selector) { return selector === 'form[data-confirm-delete]'; },
    requestSubmit() {
      this.requestSubmitCount += 1;
      harness.submit(this, null);
    }
  };
  return form;
}

function start() {
  return createHarness();
}

test('Cancel closes the confirmation, prevents deletion, and returns focus', () => {
  const harness = start();
  const trigger = {focused: false, focus() { this.focused = true; }};
  const form = createDeleteForm('Asha Patel', harness);
  const event = harness.submit(form, trigger);

  assert.equal(event.defaultPrevented, true);
  assert.equal(event.propagationStopped, true);
  assert.equal(harness.dialog.open, true);
  harness.cancel();

  assert.equal(harness.dialog.open, false);
  assert.equal(form.deleteCount, 0);
  assert.equal(trigger.focused, true);
});

test('Confirm Delete submits the original form exactly once', () => {
  const harness = start();
  const form = createDeleteForm('Tomato field task', harness);
  harness.submit(form, {});
  assert.equal(harness.message.textContent, 'Delete "Tomato field task"? This action cannot be undone.');

  harness.confirm();
  harness.confirm();

  assert.equal(form.requestSubmitCount, 1);
  assert.equal(form.deleteCount, 1);
  assert.equal(form.action, '/tasks/delete/1');
  assert.equal(form.method, 'post');
  assert.equal(harness.dialog.open, false);
});

test('confirmation content and submit target update for each selected record', () => {
  const harness = start();
  const firstForm = createDeleteForm('North field', harness);
  const secondForm = createDeleteForm('South field', harness);

  harness.submit(firstForm, {});
  assert.equal(harness.message.textContent, 'Delete "North field"? This action cannot be undone.');
  harness.cancel();

  harness.submit(secondForm, {});
  assert.equal(harness.message.textContent, 'Delete "South field"? This action cannot be undone.');
  harness.confirm();

  assert.equal(firstForm.deleteCount, 0);
  assert.equal(secondForm.deleteCount, 1);
});

test('Escape cancels the pending deletion and restores focus', () => {
  const harness = start();
  const trigger = {focused: false, focus() { this.focused = true; }};
  const form = createDeleteForm('Seed inventory', harness);
  harness.submit(form, trigger);

  harness.escape();

  assert.equal(harness.dialog.open, false);
  assert.equal(form.deleteCount, 0);
  assert.equal(trigger.focused, true);
});

test('prioritized modules provide labeled dialogs and explicit cancel and confirm actions', () => {
  const templates = [
    {file: 'farmers.html', identifier: 'data-delete-name=${x.name}', route: "@{'/farmers/delete/'+${x.id}}"},
    {file: 'crops.html', identifier: 'data-delete-name=${x.name}', route: "@{'/crops/delete/'+${x.id}}"},
    {file: 'inventory.html', identifier: 'data-delete-name=${x.itemName}', route: "@{'/inventory/delete/'+${x.id}}"},
    {file: 'tasks.html', identifier: 'data-delete-name=${x.title}', route: "@{'/tasks/delete/'+${x.id}}"}
  ];

  for (const template of templates) {
    const content = fs.readFileSync(path.join(__dirname, '../../main/resources/templates', template.file), 'utf8');
    assert.match(content, /<dialog[^>]*data-delete-confirmation[^>]*aria-labelledby="delete-confirmation-title"[^>]*aria-describedby="delete-confirmation-message"/);
    assert.match(content, /data-delete-cancel[^>]*>Cancel<\/button>/);
    assert.match(content, /data-delete-confirm[^>]*>Confirm Delete<\/button>/);
    assert.match(content, /data-confirm-delete/);
    assert.ok(content.includes(template.identifier));
    assert.ok(content.includes(template.route));
    assert.match(content, /th:if="\$\{canWrite\}" method="post" data-confirm-delete/);
  }
});
