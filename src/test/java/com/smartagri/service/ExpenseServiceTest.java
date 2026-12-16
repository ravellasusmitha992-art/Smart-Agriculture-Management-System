package com.smartagri.service;

import com.smartagri.model.Expense;
import com.smartagri.repo.ExpenseRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseServiceTest {
    private final ExpenseRepository repository = mock(ExpenseRepository.class);
    private final ExpenseService service = new ExpenseService(repository);

    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "North field", LocalDate.now(), new BigDecimal("-1"), "Seeds"));
        verifyNoInteractions(repository);
    }

    @Test void savesAndTotalsRecords() {
        when(repository.save(any(Expense.class))).thenAnswer(call -> call.getArgument(0));
        var record = service.save(null, "North field", LocalDate.now(), new BigDecimal("12.50"), "Seeds");
        assertEquals(new BigDecimal("25.00"), service.total(List.of(record, record)));
    }

    @Test void emptyTotalIsZero() {
        assertEquals(BigDecimal.ZERO, service.total(List.of()));
    }

    @Test void rejectsNullAndBlankDescription() {
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, null, LocalDate.now(), BigDecimal.ONE, "Seeds"));
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, " ", LocalDate.now(), BigDecimal.ONE, "Seeds"));
        verifyNoInteractions(repository);
    }

    @Test void rejectsNullAndFutureExpenseDate() {
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", null, BigDecimal.ONE, "Seeds"));
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", LocalDate.now().plusDays(1), BigDecimal.ONE, "Seeds"));
        verifyNoInteractions(repository);
    }

    @Test void rejectsNullZeroAndExcessiveAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", LocalDate.now(), null, "Seeds"));
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", LocalDate.now(), BigDecimal.ZERO, "Seeds"));
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", LocalDate.now(), new BigDecimal("10.123"), "Seeds"));
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", LocalDate.now(), new BigDecimal("1000000000000"), "Seeds"));
        verifyNoInteractions(repository);
    }

    @Test void rejectsBlankCategory() {
        assertThrows(IllegalArgumentException.class, () ->
            service.save(null, "Field", LocalDate.now(), BigDecimal.ONE, " "));
        verifyNoInteractions(repository);
    }

    @Test void acceptsMaximumValidAmount() {
        when(repository.save(any(Expense.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.save(null, "Field", LocalDate.now(),
            new BigDecimal("999999999999.99"), "Seeds");
        assertEquals(new BigDecimal("999999999999.99"), result.getAmount());
    }

    @Test void getsExistingExpenseById() {
        var expense = new Expense();
        when(repository.findById(5L)).thenReturn(Optional.of(expense));
        assertSame(expense, service.get(5L));
    }

    @Test void throwsWhenExpenseDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.get(99L));
    }

    @Test void listsExpensesInRepositoryOrder() {
        var records = List.of(new Expense(), new Expense());
        when(repository.findAllByOrderByExpenseDateDescIdDesc()).thenReturn(records);
        assertEquals(records, service.list());
    }

    @Test void retrievesExpensesWithinDateRange() {
        var from = LocalDate.of(2026, 1, 1);
        var to = LocalDate.of(2026, 1, 31);
        var records = List.of(new Expense());
        when(repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to)).thenReturn(records);
        assertEquals(records, service.between(from, to));
    }
}
