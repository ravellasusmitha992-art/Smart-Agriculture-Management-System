(function () {
  'use strict';

  function buttonLabel(button) {
    return button.tagName === 'INPUT' ? button.value : button.textContent;
  }

  function setButtonLabel(button, label) {
    if (button.tagName === 'INPUT') button.value = label;
    else button.textContent = label;
  }

  function attach(document) {
    const activeSubmissions = new Map();
    const submitSelector = 'button[type="submit"]:not(:disabled),button:not([type]):not(:disabled),input[type="submit"]:not(:disabled),input[type="image"]:not(:disabled)';

    const restoreSubmission = (form, state) => {
      if (state.submitter) {
        state.submitter.disabled = state.disabled;
        setButtonLabel(state.submitter, state.label);
        if (state.ariaLabel === null) state.submitter.removeAttribute('aria-label');
        else state.submitter.setAttribute('aria-label', state.ariaLabel);
      }

      if (state.ariaBusy === null) form.removeAttribute('aria-busy');
      else form.setAttribute('aria-busy', state.ariaBusy);
    };

    const restoreAllSubmissions = () => {
      for (const [form, state] of activeSubmissions) restoreSubmission(form, state);
      activeSubmissions.clear();
    };

    document.addEventListener('submit', event => {
      const form = event.target;
      if (!form || form.tagName !== 'FORM' || event.defaultPrevented) return;
      if (String(form.method).toLowerCase() !== 'post') return;

      const action = form.getAttribute('action') || form.action || '';
      if (/\/(?:login|logout)(?:[?#].*)?$/.test(action)) return;
      if (typeof form.checkValidity === 'function' && !form.checkValidity()) return;

      if (activeSubmissions.has(form)) {
        event.preventDefault();
        event.stopPropagation();
        return;
      }

      let submitter = event.submitter;
      if (!submitter || submitter.form !== form || submitter.disabled) {
        submitter = form.querySelector(submitSelector);
      }

      const state = {
        submitter,
        disabled: submitter ? submitter.disabled : false,
        label: submitter ? buttonLabel(submitter) : '',
        ariaLabel: submitter ? submitter.getAttribute('aria-label') : null,
        ariaBusy: form.getAttribute('aria-busy')
      };
      activeSubmissions.set(form, state);

      if (submitter) {
        setButtonLabel(submitter, 'Submitting...');
        submitter.disabled = true;
        if (state.ariaLabel !== null) submitter.setAttribute('aria-label', 'Submitting...');
      }
      form.setAttribute('aria-busy', 'true');
    });

    const view = document.defaultView;
    if (view && typeof view.addEventListener === 'function') {
      view.addEventListener('pageshow', restoreAllSubmissions);
    }
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') attach(document);
})();
