(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));

    const update = () => {
      const selectedStatus = filter.value || '';
      let visibleCount = 0;

      rows.forEach(row => {
        const status = row.dataset.status || '';
        row.hidden = selectedStatus !== '' && status !== selectedStatus;
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (visibleCount === 0) {
        emptyMessage.textContent = rows.length === 0
          ? 'No task records are available.'
          : `No tasks match the status "${selectedStatus}".`;
      }
    };

    filter.addEventListener('change', update);
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const filter = document.querySelector('[data-task-status-filter]');
    const tableBody = document.querySelector('[data-task-table-body]');
    const emptyMessage = document.querySelector('[data-task-empty-message]');
    if (filter && tableBody && emptyMessage) attach(filter, tableBody, emptyMessage);
  }
})();
