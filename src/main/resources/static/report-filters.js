(function () {
  'use strict';
  const MAX_DAYS = 366;
  const DAY_MS = 86400000;
  function dayNumber(value) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return null;
    const date = new Date(value + 'T00:00:00Z');
    if (!Number.isFinite(date.getTime()) || date.toISOString().slice(0, 10) !== value) return null;
    return date.getTime() / DAY_MS;
  }
  function rangeError(from, to) {
    if (!from || !to) return '';
    const start = dayNumber(from);
    const end = dayNumber(to);
    if (start === null || end === null) return 'Enter valid dates.';
    if (end < start) return 'End date must be on or after start date.';
    if (end - start > MAX_DAYS) return 'Choose a reporting period of at most 367 days.';
    return '';
  }
  function attach(form) {
    const from = form.querySelector('[name="from"]');
    const to = form.querySelector('[name="to"]');
    const message = form.querySelector('[data-range-message]');
    if (!from || !to || !message) return;
    const validate = () => {
      const error = rangeError(from.value, to.value);
      to.setCustomValidity(error);
      message.textContent = error;
    };
    from.addEventListener('input', validate);
    to.addEventListener('input', validate);
    form.addEventListener('submit', event => {
      validate();
      if (!form.checkValidity()) {
        event.preventDefault();
        form.reportValidity();
      }
    });
    validate();
  }
  if (typeof module !== 'undefined' && module.exports) module.exports = {rangeError, attach};
  if (typeof document !== 'undefined') document.querySelectorAll('[data-report-filter]').forEach(attach);
})();
