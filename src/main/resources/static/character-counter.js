(function () {
  'use strict';

  function attach(document) {
    let counterIndex = 0;

    document.querySelectorAll('input[maxlength], textarea[maxlength]').forEach(field => {
      const maximumAttribute = field.getAttribute('maxlength');
      const maximum = Number(maximumAttribute);
      if (maximumAttribute === null || maximumAttribute.trim() === '' || !Number.isInteger(maximum) || maximum < 0) return;

      let announcementId = `character-counter-announcement-${++counterIndex}`;
      while (document.getElementById(announcementId)) announcementId += '-field';

      const counter = document.createElement('small');
      counter.className = 'character-counter';
      counter.setAttribute('aria-hidden', 'true');

      const announcement = document.createElement('span');
      announcement.id = announcementId;
      announcement.className = 'character-counter-announcement';
      announcement.setAttribute('role', 'status');
      announcement.setAttribute('aria-live', 'polite');
      announcement.setAttribute('aria-atomic', 'true');

      const describedBy = (field.getAttribute('aria-describedby') || '').trim().split(/\s+/).filter(Boolean);
      if (!describedBy.includes(announcementId)) describedBy.push(announcementId);
      field.setAttribute('aria-describedby', describedBy.join(' '));

      const countText = () => {
        const current = (field.value || '').length;
        const limitText = `${current} / ${maximum} characters`;
        return current >= maximum ? `${limitText} (maximum reached)` : limitText;
      };

      const updateVisibleCount = () => {
        const current = (field.value || '').length;
        counter.textContent = countText();
        counter.classList.toggle('is-at-limit', current >= maximum);
      };

      const label = field.closest('label');
      if (label) label.appendChild(counter);
      else field.insertAdjacentElement('afterend', counter);

      updateVisibleCount();
      announcement.textContent = countText();
      const form = field.form || field.closest('form');
      (form || document.body).appendChild(announcement);

      let announcementTimer;
      field.addEventListener('input', () => {
        updateVisibleCount();
        clearTimeout(announcementTimer);
        announcementTimer = setTimeout(() => {
          announcement.textContent = countText();
        }, 500);
      });
    });
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach};
  if (typeof document !== 'undefined') attach(document);
})();
