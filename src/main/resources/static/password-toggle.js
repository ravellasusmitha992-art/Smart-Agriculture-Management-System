(function () {
  'use strict';

  function attach(document) {
    document.querySelectorAll('[data-password-toggle]').forEach(toggle => {
      const input = document.getElementById(toggle.getAttribute('aria-controls'));
      if (!input) return;

      const updateState = visible => {
        toggle.setAttribute('aria-pressed', String(visible));
        toggle.setAttribute('aria-label', visible ? 'Hide password' : 'Show password');
        toggle.textContent = visible ? 'Hide' : 'Show';
      };

      updateState(input.type === 'text');
      toggle.addEventListener('click', event => {
        event.preventDefault();
        const visible = input.type === 'password';
        input.type = visible ? 'text' : 'password';
        updateState(visible);
      });
    });
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') attach(document);
})();
