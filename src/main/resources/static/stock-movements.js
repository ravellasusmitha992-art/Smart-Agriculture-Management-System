(function () {
  'use strict';
  const MAX = 2147483647;
  function adjustmentError(current, value) {
    if (value === '') return '';
    if (!/^[+-]?\d+$/.test(value)) return 'Enter a whole number.';
    const delta = Number(value);
    if (!Number.isSafeInteger(current) || current < 0 || current > MAX) return 'Invalid current stock.';
    if (!Number.isSafeInteger(delta) || delta < -2147483648 || delta > MAX) return 'Change exceeds integer capacity.';
    if (delta === 0) return 'Stock movement cannot be zero.';
    if (current + delta < 0) return 'Issue exceeds available stock.';
    if (current + delta > MAX) return 'Receipt exceeds stock capacity.';
    return '';
  }
  function attach(form) {
    const input = form.querySelector('[name="delta"]');
    const message = form.querySelector('[data-stock-message]');
    if (!input || !message) return;
    const current = Number(form.dataset.currentStock);
    const validate = () => {
      const error = adjustmentError(current, input.value);
      input.setCustomValidity(error);
      message.textContent = error;
    };
    input.addEventListener('input', validate);
    form.addEventListener('submit', event => {
      validate();
      if (!form.checkValidity()) { event.preventDefault(); form.reportValidity(); }
    });
    validate();
  }
  if (typeof module !== 'undefined' && module.exports) module.exports = {adjustmentError, attach};
  if (typeof document !== 'undefined') document.querySelectorAll('[data-stock-adjustment]').forEach(attach);
})();
