(function () {
  'use strict';

  function attach(statusFilter, priorityFilter, tableBody, emptyMessage) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));

    const update = () => {
      const selectedStatus = statusFilter.value || '';
      const selectedPriority = priorityFilter.value || '';
      let visibleCount = 0;

      rows.forEach(row => {
        const status = row.dataset.status || '';
        const priority = row.dataset.priority || '';
        row.hidden = (selectedStatus !== '' && status !== selectedStatus)
          || (selectedPriority !== '' && priority !== selectedPriority);
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (visibleCount === 0) {
        if (rows.length === 0) {
          emptyMessage.textContent = 'No task records are available.';
        } else {
          const activeFilters = [];
          if (selectedStatus !== '') activeFilters.push(`status "${selectedStatus}"`);
          if (selectedPriority !== '') activeFilters.push(`priority "${selectedPriority}"`);
          emptyMessage.textContent = `No tasks match ${activeFilters.join(' and ')}.`;
        }
      }
    };

    statusFilter.addEventListener('change', update);
    priorityFilter.addEventListener('change', update);
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const statusFilter = document.querySelector('[data-task-status-filter]');
    const priorityFilter = document.querySelector('[data-task-priority-filter]');
    const tableBody = document.querySelector('[data-task-table-body]');
    const emptyMessage = document.querySelector('[data-task-empty-message]');
    if (statusFilter && priorityFilter && tableBody && emptyMessage) {
      attach(statusFilter, priorityFilter, tableBody, emptyMessage);
    }
  }
})();
