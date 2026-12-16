(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage) {
    const rows = Array.from(tableBody.querySelectorAll('[data-status]'));
    const update = () => {
      const selectedStatus = filter.value;
      let visibleCount = 0;
      rows.forEach(row => {
        row.hidden = selectedStatus !== '' && row.dataset.status !== selectedStatus;
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (visibleCount === 0) {
        emptyMessage.textContent = rows.length === 0
          ? 'No crop records are available.'
          : `No crops match the status "${selectedStatus}".`;
      }
    };

    filter.addEventListener('change', update);
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const filter = document.querySelector('[data-crop-status-filter]');
    const tableBody = document.querySelector('[data-crop-table-body]');
    const emptyMessage = document.querySelector('[data-crop-empty-message]');
    if (filter && tableBody && emptyMessage) attach(filter, tableBody, emptyMessage);
  }
})();
