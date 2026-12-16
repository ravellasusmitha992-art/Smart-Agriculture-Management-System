(function () {
  'use strict';

  function getLocalDate() {
    const now = new Date();
    const year = String(now.getFullYear()).padStart(4, '0');
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  function isValidDate(value) {
    const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value);
    if (!match) return false;

    const year = Number(match[1]);
    const month = Number(match[2]);
    const day = Number(match[3]);
    if (month < 1 || month > 12 || day < 1) return false;

    const leapYear = year % 4 === 0 && (year % 100 !== 0 || year % 400 === 0);
    const daysInMonth = [31, leapYear ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31];
    return day <= daysInMonth[month - 1];
  }

  function updateOverdueState(row, today) {
    const dueDate = row.dataset.dueDate || '';
    const overdue = row.dataset.status !== 'Completed'
      && isValidDate(dueDate)
      && dueDate < today;

    row.classList.toggle('overdue-task', overdue);
    const indicator = row.querySelector('[data-overdue-indicator]');
    if (indicator) indicator.hidden = !overdue;
  }

  function attach(statusFilter, priorityFilter, tableBody, emptyMessage) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));

    const update = () => {
      const selectedStatus = statusFilter.value || '';
      const selectedPriority = priorityFilter.value || '';
      const today = getLocalDate();
      let visibleCount = 0;

      rows.forEach(row => {
        const status = row.dataset.status || '';
        const priority = row.dataset.priority || '';
        updateOverdueState(row, today);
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
