(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage, lowStockToggle, searchInput, clearSearchButton, summary) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));
    const searchableValues = rows.map(row => Array.from(row.querySelectorAll('td'))
      .slice(0, 2)
      .map(cell => (cell.textContent || '').trim().toLowerCase())
      .join(' '));

    const updateSummary = () => {
      if (!summary || !summary.recordCount || !summary.quantityTotals || !summary.lowStockCount) return;
      summary.recordCount.textContent = String(rows.length);
      summary.lowStockCount.textContent = String(rows.filter(row => row.dataset.lowStock === 'true').length);

      const quantityTotals = new Map();
      rows.forEach(row => {
        const quantityValue = row.dataset.quantity;
        const unit = (row.dataset.unit || '').trim();
        if (quantityValue == null || quantityValue.trim() === '' || unit === '') return;

        const quantity = Number(quantityValue);
        if (!Number.isSafeInteger(quantity) || quantity < 0) return;
        quantityTotals.set(unit, (quantityTotals.get(unit) || 0) + quantity);
      });

      summary.quantityTotals.textContent = Array.from(quantityTotals.entries())
        .sort(([firstUnit], [secondUnit]) => firstUnit.localeCompare(secondUnit))
        .map(([unit, quantity]) => `${quantity} ${unit}`)
        .join(', ') || 'No stock quantities recorded';
    };

    const update = () => {
      updateSummary();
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
    const summary = {
      recordCount: document.querySelector('[data-inventory-total-records]'),
      quantityTotals: document.querySelector('[data-inventory-quantity-totals]'),
      lowStockCount: document.querySelector('[data-inventory-low-stock-count]')
    };
    if (filter && tableBody && emptyMessage) {
      attach(filter, tableBody, emptyMessage, lowStockToggle, searchInput, clearSearchButton, summary);
    }
  }
})();
