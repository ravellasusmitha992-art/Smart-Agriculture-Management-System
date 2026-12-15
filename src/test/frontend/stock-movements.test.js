const {test} = require('node:test');
const assert = require('node:assert/strict');
const {adjustmentError, attach} = require('../../main/resources/static/stock-movements.js');
test('accepts receipts and exact stock depletion', () => {
  assert.equal(adjustmentError(5, '7'), '');
  assert.equal(adjustmentError(5, '-5'), '');
  assert.equal(adjustmentError(5, ''), '');
});
test('rejects fractional, zero and excessive adjustments', () => {
  assert.match(adjustmentError(5, '1.5'), /whole number/);
  assert.match(adjustmentError(5, '0'), /zero/);
  assert.match(adjustmentError(5, '-6'), /available stock/);
  assert.match(adjustmentError(2147483647, '1'), /capacity/);
  assert.match(adjustmentError(5, '9007199254740992'), /capacity/);
});
test('updates validity after user corrects an issue', () => {
  let listener;
  const input = {value: '-6', setCustomValidity(v) { this.error = v; }, addEventListener(name, fn) { listener = fn; }};
  const message = {};
  const form = {dataset: {currentStock: '5'}, querySelector: selector => selector === '[name="delta"]' ? input : message, addEventListener() {}};
  attach(form);
  assert.match(input.error, /available stock/);
  input.value = '-3'; listener();
  assert.equal(input.error, ''); assert.equal(message.textContent, '');
});
