(function () {
  'use strict';

  function attach(document) {
    const dialog = document.querySelector('[data-delete-confirmation]');
    const message = document.querySelector('[data-delete-confirmation-message]');
    const cancelButton = document.querySelector('[data-delete-cancel]');
    const confirmButton = document.querySelector('[data-delete-confirm]');
    if (!dialog || !message || !cancelButton || !confirmButton) return;

    let pendingForm = null;
    let pendingTrigger = null;
    let approvedForm = null;

    const restoreFocus = () => {
      const trigger = pendingTrigger;
      pendingTrigger = null;
      if (trigger && typeof trigger.focus === 'function' && document.contains(trigger)) trigger.focus();
    };

    const handleSubmit = event => {
      const form = event.target;
      if (!form || typeof form.matches !== 'function' || !form.matches('form[data-confirm-delete]')) return;
      if (approvedForm === form) {
        approvedForm = null;
        return;
      }

      event.preventDefault();
      event.stopPropagation();
      if (pendingForm) return;

      pendingForm = form;
      pendingTrigger = event.submitter || document.activeElement;
      message.textContent = `Delete "${form.dataset.deleteName || 'this record'}"? This action cannot be undone.`;
      if (!dialog.open) dialog.showModal();
    };

    cancelButton.addEventListener('click', event => {
      event.preventDefault();
      event.stopPropagation();
      pendingForm = null;
      if (dialog.open) dialog.close();
    });

    confirmButton.addEventListener('click', event => {
      event.preventDefault();
      event.stopPropagation();
      if (!pendingForm) return;

      const form = pendingForm;
      pendingForm = null;
      pendingTrigger = null;
      if (dialog.open) dialog.close();
      approvedForm = form;
      form.requestSubmit();
    });

    dialog.addEventListener('cancel', () => {
      pendingForm = null;
    });
    dialog.addEventListener('close', restoreFocus);
    document.addEventListener('submit', handleSubmit, true);
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') attach(document);
})();
