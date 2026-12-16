(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage, seasonFilter, cropCounts) {
    const rows = Array.from(tableBody.querySelectorAll('[data-status]'));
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
      let visibleCount = 0;
      rows.forEach(row => {
        const statusMatches = selectedStatus === '' || row.dataset.status === selectedStatus;
        const seasonMatches = selectedSeason === '' || row.dataset.season === selectedSeason;
        row.hidden = !statusMatches || !seasonMatches;
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (visibleCount === 0) {
        if (rows.length === 0) {
          emptyMessage.textContent = 'No crop records are available.';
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
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const filter = document.querySelector('[data-crop-status-filter]');
    const seasonFilter = document.querySelector('[data-crop-season-filter]');
    const tableBody = document.querySelector('[data-crop-table-body]');
    const emptyMessage = document.querySelector('[data-crop-empty-message]');
    const cropCounts = Array.from(document.querySelectorAll('[data-crop-count]'));
    if (filter && tableBody && emptyMessage) attach(filter, tableBody, emptyMessage, seasonFilter, cropCounts);
  }
})();
