(function () {
  'use strict';

  function attach(searchInput, tableBody, emptyMessage, clearSearchButton, recordCount) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));
    const farmerNames = rows.map(row => {
      const nameCell = row.querySelector('td');
      return nameCell ? nameCell.textContent.trim().toLowerCase() : '';
    });

    const update = () => {
      const searchTerm = searchInput.value.trim();
      const normalizedSearchTerm = searchTerm.toLowerCase();
      let visibleCount = 0;

      rows.forEach((row, index) => {
        row.hidden = normalizedSearchTerm !== '' && !farmerNames[index].includes(normalizedSearchTerm);
        if (!row.hidden) visibleCount += 1;
      });

      if (recordCount) {
        const farmerLabel = rows.length === 1 ? 'farmer' : 'farmers';
        recordCount.textContent = searchTerm === ''
          ? `${rows.length} ${farmerLabel} total`
          : `Showing ${visibleCount} of ${rows.length} farmers`;
      }

      emptyMessage.hidden = visibleCount > 0;
      clearSearchButton.disabled = searchTerm === '';
      if (visibleCount === 0) {
        emptyMessage.textContent = rows.length === 0
          ? 'No farmer records are available.'
          : `No farmers match "${searchTerm}".`;
      }
    };

    searchInput.addEventListener('input', update);
    clearSearchButton.addEventListener('click', () => {
      searchInput.value = '';
      update();
      searchInput.focus();
    });
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const searchInput = document.querySelector('[data-farmer-search]');
    const tableBody = document.querySelector('[data-farmer-table-body]');
    const emptyMessage = document.querySelector('[data-farmer-empty-message]');
    const clearSearchButton = document.querySelector('[data-farmer-search-clear]');
    const recordCount = document.querySelector('[data-farmer-record-count]');
    if (searchInput && tableBody && emptyMessage && clearSearchButton) {
      attach(searchInput, tableBody, emptyMessage, clearSearchButton, recordCount);
    }
  }
})();
