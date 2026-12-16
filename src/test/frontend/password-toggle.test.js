const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const {attach} = require('../../main/resources/static/password-toggle.js');

function createControl(id, value) {
  const attributes = new Map([
    ['aria-controls', id],
    ['aria-pressed', 'false'],
    ['aria-label', 'Show password']
  ]);
  const input = {id, type: 'password', value};
  let clickListener;
  const button = {
    type: 'button',
    textContent: 'Show',
    addEventListener(name, listener) {
      if (name === 'click') clickListener = listener;
    },
    getAttribute(name) { return attributes.has(name) ? attributes.get(name) : null; },
    setAttribute(name, value) { attributes.set(name, value); },
    click() {
      const event = {
        defaultPrevented: false,
        preventDefault() { this.defaultPrevented = true; }
      };
      clickListener(event);
      if (!event.defaultPrevented && this.type !== 'button' && this.form) this.form.submit();
      return event;
    }
  };
  return {input, button};
}

function initialize(controls) {
  const inputs = new Map(controls.map(control => [control.input.id, control.input]));
  const document = {
    querySelectorAll: selector => selector === '[data-password-toggle]'
      ? controls.map(control => control.button)
      : [],
    getElementById: id => inputs.get(id) || null
  };
  attach(document);
}

test('Show reveals the password and updates the accessible toggle state', () => {
  const control = createControl('password', 'secret value');
  initialize([control]);

  const event = control.button.click();

  assert.equal(event.defaultPrevented, true);
  assert.equal(control.input.type, 'text');
  assert.equal(control.input.value, 'secret value');
  assert.equal(control.button.textContent, 'Hide');
  assert.equal(control.button.getAttribute('aria-pressed'), 'true');
  assert.equal(control.button.getAttribute('aria-label'), 'Hide password');
});

test('Hide masks the password without changing its value', () => {
  const control = createControl('password', 'secret value');
  initialize([control]);

  control.button.click();
  control.button.click();

  assert.equal(control.input.type, 'password');
  assert.equal(control.input.value, 'secret value');
  assert.equal(control.button.textContent, 'Show');
  assert.equal(control.button.getAttribute('aria-pressed'), 'false');
  assert.equal(control.button.getAttribute('aria-label'), 'Show password');
});

test('toggles multiple password fields independently', () => {
  const first = createControl('current-password', 'first value');
  const second = createControl('new-password', 'second value');
  initialize([first, second]);

  first.button.click();

  assert.equal(first.input.type, 'text');
  assert.equal(second.input.type, 'password');
  assert.equal(first.input.value, 'first value');
  assert.equal(second.input.value, 'second value');
  assert.equal(first.button.getAttribute('aria-pressed'), 'true');
  assert.equal(second.button.getAttribute('aria-pressed'), 'false');
});

test('uses a non-submit button so toggling cannot submit the login form', () => {
  const control = createControl('password', 'secret value');
  let submissions = 0;
  control.button.form = {submit() { submissions += 1; }};
  initialize([control]);

  const event = control.button.click();

  assert.equal(control.button.type, 'button');
  assert.equal(event.defaultPrevented, true);
  assert.equal(submissions, 0);
});

test('login retains required and autocomplete attributes and includes the toggle script', () => {
  const login = fs.readFileSync(path.join(__dirname, '../../main/resources/templates/login.html'), 'utf8');

  assert.match(login, /type="password" autocomplete="current-password" required/);
  assert.match(login, /type="button"[^>]*data-password-toggle[^>]*aria-controls="password"[^>]*aria-pressed="false"[^>]*aria-label="Show password"/);
  assert.match(login, /password-toggle\.js/);
});
