const {test} = require('node:test');
const assert = require('node:assert/strict');
const {rangeError, attach} = require('../../main/resources/static/report-filters.js');

test('accepts inclusive reporting boundaries and same-day reports', () => {
  assert.equal(rangeError('2024-01-01', '2025-01-01'), '');
  assert.equal(rangeError('2024-02-29', '2024-02-29'), '');
});
test('rejects reversed dates and oversized periods', () => {
  assert.match(rangeError('2024-01-02', '2024-01-01'), /on or after/);
  assert.match(rangeError('2024-01-01', '2025-01-02'), /367 days/);
});
test('rejects invalid calendar days without using local timezone', () => {
  assert.match(rangeError('2023-02-29', '2023-03-01'), /valid dates/);
  assert.equal(rangeError('2024-03-10', '2024-03-11'), '');
  assert.equal(rangeError('', '2024-03-11'), '');
});
test('updates native validity and blocks invalid submission', () => {
  const listeners = {};
  const from = {value: '2024-02-01', addEventListener: (name, fn) => { listeners.from = fn; }};
  const to = {value: '2024-01-01', error: '', setCustomValidity(value) { this.error = value; }, addEventListener: (name, fn) => { listeners.to = fn; }};
  const message = {textContent: ''};
  let prevented = false, reported = false;
  const form = {
    querySelector: selector => ({'[name="from"]': from, '[name="to"]': to, '[data-range-message]': message})[selector],
    addEventListener: (name, fn) => { listeners[name] = fn; },
    checkValidity: () => to.error === '',
    reportValidity: () => { reported = true; }
  };
  attach(form);
  assert.match(message.textContent, /on or after/);
  listeners.submit({preventDefault() { prevented = true; }});
  assert.equal(prevented, true);
  assert.equal(reported, true);
  to.value = '2024-02-02'; listeners.to();
  assert.equal(to.error, ''); assert.equal(message.textContent, '');
});
