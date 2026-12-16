(function () {
  'use strict';

  const collator = new Intl.Collator(undefined, {numeric: true, sensitivity: 'base'});

  function normalize(value) {
    return String(value == null ? '' : value).replace(/\s+/g, ' ').trim();
  }

  function parseDate(value) {
    const match = /^(\d{4})-(\d{2})-(\d{2})(?:T.*)?$/.exec(value);
    if (!match) return null;

    const year = Number(match[1]);
    const month = Number(match[2]);
    const day = Number(match[3]);
    const leapYear = year % 4 === 0 && (year % 100 !== 0 || year % 400 === 0);
    const daysInMonth = [31, leapYear ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31];
    if (month < 1 || month > 12 || day < 1 || day > daysInMonth[month - 1]) return null;

    const timestamp = Date.parse(value);
    return Number.isFinite(timestamp) ? timestamp : null;
  }

  function parseNumber(value) {
    const normalized = value.replace(/^(?:INR\s*|[\u20B9$€£]\s*)/i, '').replace(/,/g, '');
    const match = /^([+-]?(?:\d+(?:\.\d+)?|\.\d+))(?:\s*(?:%|[a-z][a-z0-9]*(?:\/[a-z][a-z0-9]*)?))?$/i.exec(normalized);
    if (!match) return null;

    const number = Number(match[1]);
    return Number.isFinite(number) ? number : null;
  }

  function classify(value) {
    const text = normalize(value);
    if (text === '') return {type: 'empty', value: ''};

    const date = parseDate(text);
    if (date !== null) return {type: 'date', value: date, text};

    const number = parseNumber(text);
    if (number !== null) return {type: 'number', value: number, text};

    return {type: 'text', value: text, text};
  }

  function compareValues(firstValue, secondValue) {
    const first = classify(firstValue);
    const second = classify(secondValue);
    if (first.type === 'empty' || second.type === 'empty') {
      if (first.type === second.type) return 0;
      return first.type === 'empty' ? 1 : -1;
    }

    if (first.type === second.type && (first.type === 'date' || first.type === 'number')) {
      return first.value < second.value ? -1 : first.value > second.value ? 1 : 0;
    }
    return collator.compare(first.text, second.text);
  }

  function cellValue(cell) {
    if (!cell) return '';
    if (cell.dataset && Object.prototype.hasOwnProperty.call(cell.dataset, 'sortValue')) {
      return normalize(cell.dataset.sortValue);
    }
    const time = cell.querySelector && cell.querySelector('time[datetime]');
    const datetime = time && time.getAttribute('datetime');
    return normalize(datetime || cell.textContent);
  }

  function attach(table) {
    if (!table || !table.tBodies || table.tBodies.length === 0
      || (table.dataset && table.dataset.columnSortInitialized === 'true')) return;

    const headers = Array.from(table.querySelectorAll('thead th'));
    const sortableHeaders = [];
    headers.forEach((header, columnIndex) => {
      const label = normalize(header.textContent);
      if (label === '' || /^(?:actions?|operations?)$/i.test(label)
        || (header.dataset && header.dataset.noSort === 'true')
        || (header.querySelector && header.querySelector('button'))) return;

      const button = table.ownerDocument.createElement('button');
      button.type = 'button';
      button.className = 'table-sort-button';
      while (header.firstChild) button.appendChild(header.firstChild);
      header.appendChild(button);
      header.setAttribute('aria-sort', 'none');
      button.setAttribute('aria-label', `Sort by ${label} ascending`);
      sortableHeaders.push({header, button, label, columnIndex});
    });

    if (sortableHeaders.length === 0) return;
    if (table.dataset) table.dataset.columnSortInitialized = 'true';

    let activeColumn = -1;
    let direction = 'ascending';

    const sortTable = columnIndex => {
      direction = activeColumn === columnIndex && direction === 'ascending' ? 'descending' : 'ascending';
      activeColumn = columnIndex;

      Array.from(table.tBodies).forEach(body => {
        const rows = Array.from(body.rows);
        const sortableRows = rows.filter(row => !Array.from(row.cells).some(cell => cell.colSpan > 1));
        const fixedRows = rows.filter(row => Array.from(row.cells).some(cell => cell.colSpan > 1));
        sortableRows.sort((first, second) => {
          const firstValue = cellValue(first.cells[columnIndex]);
          const secondValue = cellValue(second.cells[columnIndex]);
          const firstEmpty = normalize(firstValue) === '';
          const secondEmpty = normalize(secondValue) === '';
          if (firstEmpty || secondEmpty) {
            if (firstEmpty === secondEmpty) return 0;
            return firstEmpty ? 1 : -1;
          }
          const result = compareValues(firstValue, secondValue);
          return direction === 'ascending' ? result : -result;
        });
        sortableRows.concat(fixedRows).forEach(row => body.appendChild(row));
      });

      sortableHeaders.forEach(({header, button, label, columnIndex: headerIndex}) => {
        if (headerIndex === activeColumn) {
          header.setAttribute('aria-sort', direction);
          const nextDirection = direction === 'ascending' ? 'descending' : 'ascending';
          button.setAttribute('aria-label',
            `Sorted by ${label} ${direction}; activate to sort ${nextDirection}`);
        } else {
          header.setAttribute('aria-sort', 'none');
          button.setAttribute('aria-label', `Sort by ${label} ascending`);
        }
      });
    };

    sortableHeaders.forEach(({button, columnIndex}) => {
      button.addEventListener('click', () => sortTable(columnIndex));
    });
  }

  if (typeof module !== 'undefined' && module.exports) module.exports = {attach, compareValues};
  if (typeof document !== 'undefined') {
    document.querySelectorAll('table').forEach(attach);
  }
})();
