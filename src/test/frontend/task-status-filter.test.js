const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/task-status-filter.js');

const supportedStatuses = ['Pending', 'In Progress', 'Completed'];

function setup(statuses) {
  const rows = statuses.map(status => ({
    dataset: status == null ? {} : {status},
    hidden: false
  }));
  const listeners = {};
  const filter = {
    value: '',
    addEventListener(name, listener) { listeners[name] = listener; }
  };
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(filter, tableBody, emptyMessage);

  return {
    rows,
    emptyMessage,
    select(status) {
      filter.value = status;
      listeners.change();
    }
  };
}

test('filters tasks by every supported status', () => {
  const {rows, select, emptyMessage} = setup(supportedStatuses);

  for (const status of supportedStatuses) {
    select(status);
    assert.deepEqual(rows.map(row => !row.hidden), supportedStatuses.map(taskStatus => taskStatus === status));
    assert.equal(emptyMessage.hidden, true);
  }
});

test('switches directly between statuses and All Statuses restores every task', () => {
  const {rows, select} = setup(['Pending', 'In Progress', 'Completed']);

  select('Pending');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  select('Completed');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, true]);
  select('');
  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true]);
});

test('shows a helpful message when no task matches the selected status', () => {
  const {rows, select, emptyMessage} = setup(['Pending', 'Completed']);

  select('In Progress');

  assert.deepEqual(rows.map(row => row.hidden), [true, true]);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No tasks match the status "In Progress".');
});

test('handles an empty task list', () => {
  const {rows, select, emptyMessage} = setup([]);

  assert.equal(rows.length, 0);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No task records are available.');
  select('Pending');
  assert.equal(emptyMessage.textContent, 'No task records are available.');
});

test('handles missing and unexpected status values safely', () => {
  const {rows, select, emptyMessage} = setup([null, '', 'Blocked', 'Pending']);

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true, true]);
  select('Pending');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, false, true]);
  assert.equal(emptyMessage.hidden, true);
  select('In Progress');
  assert.deepEqual(rows.map(row => row.hidden), [true, true, true, true]);
  assert.equal(emptyMessage.textContent, 'No tasks match the status "In Progress".');
});
