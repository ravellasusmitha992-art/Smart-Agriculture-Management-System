const {test} = require('node:test');
const assert = require('node:assert/strict');
const {attach} = require('../../main/resources/static/task-status-filter.js');

const supportedStatuses = ['Pending', 'In Progress', 'Completed'];
const supportedPriorities = ['Low', 'Medium', 'High'];

function setup(records) {
  const rows = records.map(record => ({
    dataset: {
      ...(record.status == null ? {} : {status: record.status}),
      ...(record.priority == null ? {} : {priority: record.priority})
    },
    hidden: false
  }));
  const listeners = {};
  const statusFilter = {value: '', addEventListener(name, listener) { listeners.status = listener; }};
  const priorityFilter = {value: '', addEventListener(name, listener) { listeners.priority = listener; }};
  const tableBody = {querySelectorAll: selector => selector === 'tr' ? rows : []};
  const emptyMessage = {hidden: true, textContent: ''};
  attach(statusFilter, priorityFilter, tableBody, emptyMessage);

  return {
    rows,
    emptyMessage,
    selectStatus(status) {
      statusFilter.value = status;
      listeners.status();
    },
    selectPriority(priority) {
      priorityFilter.value = priority;
      listeners.priority();
    }
  };
}

test('filters tasks by every supported status', () => {
  const {rows, selectStatus, emptyMessage} = setup(supportedStatuses.map(status => ({status})));

  for (const status of supportedStatuses) {
    selectStatus(status);
    assert.deepEqual(rows.map(row => !row.hidden), supportedStatuses.map(taskStatus => taskStatus === status));
    assert.equal(emptyMessage.hidden, true);
  }
});

test('switches directly between statuses and All Statuses restores every task', () => {
  const {rows, selectStatus} = setup(supportedStatuses.map(status => ({status})));

  selectStatus('Pending');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  selectStatus('Completed');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, true]);
  selectStatus('');
  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true]);
});

test('shows a helpful message when no task matches the selected status', () => {
  const {rows, selectStatus, emptyMessage} = setup([{status: 'Pending'}, {status: 'Completed'}]);

  selectStatus('In Progress');

  assert.deepEqual(rows.map(row => row.hidden), [true, true]);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No tasks match status "In Progress".');
});

test('handles an empty task list', () => {
  const {rows, selectStatus, selectPriority, emptyMessage} = setup([]);

  assert.equal(rows.length, 0);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No task records are available.');
  selectStatus('Pending');
  selectPriority('High');
  assert.equal(emptyMessage.textContent, 'No task records are available.');
});

test('handles missing and unexpected status values safely', () => {
  const {rows, selectStatus, emptyMessage} = setup([{}, {status: ''}, {status: 'Blocked'}, {status: 'Pending'}]);

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true, true]);
  selectStatus('Pending');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, false, true]);
  assert.equal(emptyMessage.hidden, true);
  selectStatus('In Progress');
  assert.deepEqual(rows.map(row => row.hidden), [true, true, true, true]);
  assert.equal(emptyMessage.textContent, 'No tasks match status "In Progress".');
});

test('filters tasks by every supported priority', () => {
  const {rows, selectPriority, emptyMessage} = setup(supportedPriorities.map(priority => ({priority})));

  for (const priority of supportedPriorities) {
    selectPriority(priority);
    assert.deepEqual(rows.map(row => !row.hidden), supportedPriorities.map(taskPriority => taskPriority === priority));
    assert.equal(emptyMessage.hidden, true);
  }
});

test('switches priorities and All Priorities restores rows matching the active status', () => {
  const {rows, selectStatus, selectPriority} = setup([
    {status: 'Pending', priority: 'Low'},
    {status: 'Pending', priority: 'High'},
    {status: 'Completed', priority: 'High'}
  ]);

  selectStatus('Pending');
  selectPriority('Low');
  assert.deepEqual(rows.map(row => !row.hidden), [true, false, false]);
  selectPriority('High');
  assert.deepEqual(rows.map(row => !row.hidden), [false, true, false]);
  selectPriority('');
  assert.deepEqual(rows.map(row => !row.hidden), [true, true, false]);
});

test('All Statuses resets only the status filter', () => {
  const {rows, selectStatus, selectPriority} = setup([
    {status: 'Pending', priority: 'High'},
    {status: 'Completed', priority: 'High'},
    {status: 'Pending', priority: 'Low'}
  ]);

  selectStatus('Pending');
  selectPriority('High');
  selectStatus('');

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, false]);
});

test('combines status and priority and reports when no tasks match both', () => {
  const {rows, selectStatus, selectPriority, emptyMessage} = setup([
    {status: 'Pending', priority: 'Low'},
    {status: 'Completed', priority: 'High'}
  ]);

  selectStatus('Pending');
  selectPriority('High');

  assert.deepEqual(rows.map(row => row.hidden), [true, true]);
  assert.equal(emptyMessage.hidden, false);
  assert.equal(emptyMessage.textContent, 'No tasks match status "Pending" and priority "High".');
});

test('handles missing and unexpected priority values safely', () => {
  const {rows, selectPriority, emptyMessage} = setup([
    {status: 'Pending'},
    {status: 'Pending', priority: ''},
    {status: 'Pending', priority: 'Urgent'},
    {status: 'Pending', priority: 'Low'}
  ]);

  assert.deepEqual(rows.map(row => !row.hidden), [true, true, true, true]);
  selectPriority('Low');
  assert.deepEqual(rows.map(row => !row.hidden), [false, false, false, true]);
  assert.equal(emptyMessage.hidden, true);
  selectPriority('High');
  assert.deepEqual(rows.map(row => row.hidden), [true, true, true, true]);
  assert.equal(emptyMessage.textContent, 'No tasks match priority "High".');
});
