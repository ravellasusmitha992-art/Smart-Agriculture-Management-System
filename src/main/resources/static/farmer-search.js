(function () {
  'use strict';

  function formatFarmerPhone(phone) {
    if (phone == null) return '';
    const value = String(phone);
    return /^\d{10}$/.test(value) ? `${value.slice(0, 5)} ${value.slice(5)}` : value;
  }

  function attach(searchInput, tableBody, emptyMessage, clearSearchButton, recordCount, copyFeedback, clipboard) {
    const rows = Array.from(tableBody.querySelectorAll('tr'));
    rows.forEach(row => {
      const phoneCell = row.querySelector('[data-farmer-phone]');
      if (phoneCell) phoneCell.textContent = formatFarmerPhone(phoneCell.dataset.rawPhone);
    });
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

    rows.forEach(row => {
      const copyButton = row.querySelector('[data-copy-farmer-email]');
      if (!copyButton) return;

      copyButton.addEventListener('click', async () => {
        const emailCell = row.querySelector('[data-farmer-email]');
        const email = emailCell ? emailCell.textContent.trim() : '';
        if (email === '') {
          copyFeedback.textContent = 'This farmer has no email address to copy.';
          copyFeedback.hidden = false;
          return;
        }
        if (!clipboard || typeof clipboard.writeText !== 'function') {
          copyFeedback.textContent = 'Clipboard access is unavailable. Please copy the email manually.';
          copyFeedback.hidden = false;
          return;
        }

        try {
          await clipboard.writeText(email);
          copyFeedback.textContent = 'Email copied';
        } catch (error) {
          copyFeedback.textContent = 'Could not copy email. Please copy it manually.';
        }
        copyFeedback.hidden = false;
      });
    });

    update();
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach, formatFarmerPhone};
  if (typeof document !== 'undefined') {
    const searchInput = document.querySelector('[data-farmer-search]');
    const tableBody = document.querySelector('[data-farmer-table-body]');
    const emptyMessage = document.querySelector('[data-farmer-empty-message]');
    const clearSearchButton = document.querySelector('[data-farmer-search-clear]');
    const recordCount = document.querySelector('[data-farmer-record-count]');
    const copyFeedback = document.querySelector('[data-farmer-copy-feedback]');
    const clipboard = typeof navigator !== 'undefined' ? navigator.clipboard : null;
    if (searchInput && tableBody && emptyMessage && clearSearchButton && copyFeedback) {
      attach(searchInput, tableBody, emptyMessage, clearSearchButton, recordCount, copyFeedback, clipboard);
    }
  }
})();
