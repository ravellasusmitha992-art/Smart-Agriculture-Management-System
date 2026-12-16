(function () {
  'use strict';

  function attach(filter, tableBody, emptyMessage, lowStockToggle) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));

    const update = () => {
      const selectedCategory = filter.value;
      const lowStockOnly = lowStockToggle ? lowStockToggle.checked : false;
      let visibleCount = 0;

      rows.forEach(row => {
        const category = row.dataset.category || '';
        const categoryMatches = selectedCategory === '' || category === selectedCategory;
        const lowStockMatches = !lowStockOnly || row.dataset.lowStock === 'true';
        row.hidden = !categoryMatches || !lowStockMatches;
        if (!row.hidden) visibleCount += 1;
      });

      emptyMessage.hidden = visibleCount > 0;
      if (visibleCount === 0) {
        emptyMessage.textContent = rows.length === 0
          ? 'No inventory records are available.'
          : lowStockOnly && selectedCategory !== ''
            ? `No low-stock inventory records match the category "${selectedCategory}".`
            : lowStockOnly
              ? 'No low-stock inventory records are available.'
              : `No inventory records match the category "${selectedCategory}".`;
      }
    };

    filter.addEventListener('change', update);
    if (lowStockToggle) lowStockToggle.addEventListener('change', update);
    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') {
    const filter = document.querySelector('[data-inventory-category-filter]');
    const lowStockToggle = document.querySelector('[data-inventory-low-stock-only]');
    const tableBody = document.querySelector('[data-inventory-table-body]');
    const emptyMessage = document.querySelector('[data-inventory-empty-message]');
    if (filter && tableBody && emptyMessage) attach(filter, tableBody, emptyMessage, lowStockToggle);
  }
})();
