(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage, seasonFilter, cropCounts, searchInput, clearSearchButton) {
    const rows = Array.from(tableBody.querySelectorAll('[data-status]'));
    const cropNames = rows.map(row => {
      const nameCell = row.querySelector('td');
      return nameCell ? nameCell.textContent.trim().toLowerCase() : '';
    });
    const statusCounts = new Map([
      ['Planned', 0],
      ['Growing', 0],
      ['Harvested', 0]
    ]);
    rows.forEach(row => {
      if (statusCounts.has(row.dataset.status)) {
        statusCounts.set(row.dataset.status, statusCounts.get(row.dataset.status) + 1);
      }
    });
    (cropCounts || []).forEach(count => {
      count.textContent = String(statusCounts.get(count.dataset.cropCount) || 0);
    });

    const update = () => {
      const selectedStatus = filter.value;
      const selectedSeason = seasonFilter ? seasonFilter.value : '';
      const searchTerm = searchInput ? searchInput.value.trim() : '';
      const normalizedSearchTerm = searchTerm.toLowerCase();
      let visibleCount = 0;
      rows.forEach((row, index) => {
        const statusMatches = selectedStatus === '' || row.dataset.status === selectedStatus;
        const seasonMatches = selectedSeason === '' || row.dataset.season === selectedSeason;
        const nameMatches = normalizedSearchTerm === '' || cropNames[index].includes(normalizedSearchTerm);
        row.hidden = !statusMatches || !seasonMatches || !nameMatches;
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (clearSearchButton) clearSearchButton.disabled = searchTerm === '';
      if (visibleCount === 0) {
        if (rows.length === 0) {
          emptyMessage.textContent = 'No crop records are available.';
        } else if (searchTerm !== '') {
          const criteria = [`crop name "${searchTerm}"`];
          if (selectedSeason !== '') criteria.push(`season "${selectedSeason}"`);
          if (selectedStatus !== '') criteria.push(`status "${selectedStatus}"`);
          emptyMessage.textContent = `No crops match ${criteria.join(', ')}.`;
        } else if (selectedSeason !== '' && selectedStatus !== '') {
          emptyMessage.textContent = `No crops match the season "${selectedSeason}" and status "${selectedStatus}".`;
        } else if (selectedSeason !== '') {
          emptyMessage.textContent = `No crops match the season "${selectedSeason}".`;
        } else {
          emptyMessage.textContent = `No crops match the status "${selectedStatus}".`;
        }
      }
    };

    filter.addEventListener('change', update);
    if (seasonFilter) seasonFilter.addEventListener('change', update);
    if (searchInput) searchInput.addEventListener('input', update);
    if (clearSearchButton && searchInput) {
      clearSearchButton.addEventListener('click', () => {
        searchInput.value = '';
        update();
        searchInput.focus();
      });
    }
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const filter = document.querySelector('[data-crop-status-filter]');
    const seasonFilter = document.querySelector('[data-crop-season-filter]');
    const tableBody = document.querySelector('[data-crop-table-body]');
    const emptyMessage = document.querySelector('[data-crop-empty-message]');
    const cropCounts = Array.from(document.querySelectorAll('[data-crop-count]'));
    const searchInput = document.querySelector('[data-crop-name-search]');
    const clearSearchButton = document.querySelector('[data-crop-search-clear]');
    if (filter && tableBody && emptyMessage) {
      attach(filter, tableBody, emptyMessage, seasonFilter, cropCounts, searchInput, clearSearchButton);
    }
  }
})();
