(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage, lowStockToggle, searchInput, clearSearchButton) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));
    const searchableValues = rows.map(row => Array.from(row.querySelectorAll('td'))
      .slice(0, 2)
      .map(cell => (cell.textContent || '').trim().toLowerCase())
      .join(' '));

    const update = () => {
      const selectedCategory = filter.value;
      const lowStockOnly = lowStockToggle ? lowStockToggle.checked : false;
      const searchQuery = searchInput ? searchInput.value.trim() : '';
      const normalizedSearchQuery = searchQuery.toLowerCase();
      let visibleCount = 0;

      rows.forEach((row, index) => {
        const category = row.dataset.category || '';
        const categoryMatches = selectedCategory === '' || category === selectedCategory;
        const lowStockMatches = !lowStockOnly || row.dataset.lowStock === 'true';
        const searchMatches = normalizedSearchQuery === '' || searchableValues[index].includes(normalizedSearchQuery);
        row.hidden = !categoryMatches || !lowStockMatches || !searchMatches;
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (clearSearchButton) clearSearchButton.disabled = searchQuery === '';
      if (visibleCount === 0) {
        if (rows.length === 0) {
          emptyMessage.textContent = 'No inventory records are available.';
        } else if (searchQuery !== '') {
          const criteria = [`"${searchQuery}"`];
          if (selectedCategory !== '') criteria.push(`category "${selectedCategory}"`);
          if (lowStockOnly) criteria.push('low-stock only');
          emptyMessage.textContent = `No inventory records match ${criteria.join(', ')}.`;
        } else if (lowStockOnly && selectedCategory !== '') {
          emptyMessage.textContent = `No low-stock inventory records match the category "${selectedCategory}".`;
        } else if (lowStockOnly) {
          emptyMessage.textContent = 'No low-stock inventory records are available.';
        } else {
          emptyMessage.textContent = `No inventory records match the category "${selectedCategory}".`;
        }
      }
    };

    filter.addEventListener('change', update);
    if (lowStockToggle) lowStockToggle.addEventListener('change', update);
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
    const filter = document.querySelector('[data-inventory-category-filter]');
    const lowStockToggle = document.querySelector('[data-inventory-low-stock-only]');
    const tableBody = document.querySelector('[data-inventory-table-body]');
    const emptyMessage = document.querySelector('[data-inventory-empty-message]');
    const searchInput = document.querySelector('[data-inventory-search]');
    const clearSearchButton = document.querySelector('[data-inventory-search-clear]');
    if (filter && tableBody && emptyMessage) {
      attach(filter, tableBody, emptyMessage, lowStockToggle, searchInput, clearSearchButton);
    }
  }
})();
