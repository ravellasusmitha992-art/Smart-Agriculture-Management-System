package com.smartagri.service;

import com.smartagri.model.Expense;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BudgetReportServiceTest {

    @Test
    void calculatesBalanceFromSelectedExpenses() {
        var expenses = mock(ExpenseService.class);
        var date = LocalDate.of(2024, 1, 1);
        var row = expense("Fuel", "25");

        when(expenses.between(date, date)).thenReturn(List.of(row));

        var result = new BudgetReportService(expenses)
                .report(new ReportPeriod(date, date), new BigDecimal("100"));

        assertEquals(new BigDecimal("75"), result.analysis().remaining());
        verify(expenses).between(date, date);
    }

    @Test
    void returnsFullBudgetWhenNoExpensesExist() {
        var expenses = mock(ExpenseService.class);
        var date = LocalDate.of(2024, 1, 1);

        when(expenses.between(date, date)).thenReturn(List.of());

        var result = new BudgetReportService(expenses)
                .report(new ReportPeriod(date, date), new BigDecimal("500"));

        assertEquals(BigDecimal.ZERO, result.analysis().spent());
        assertEquals(new BigDecimal("500"), result.analysis().remaining());
        assertEquals(new BigDecimal("0.00"), result.analysis().utilizationPercent());
        assertTrue(result.analysis().categories().isEmpty());
    }

    @Test
    void aggregatesExpensesByCategory() {
        var expenses = mock(ExpenseService.class);
        var date = LocalDate.of(2024, 2, 1);

        when(expenses.between(date, date)).thenReturn(List.of(
                expense("Fuel", "20"),
                expense("Fuel", "30"),
                expense("Seeds", "10")
        ));

        var result = new BudgetReportService(expenses)
                .report(new ReportPeriod(date, date), new BigDecimal("100"));

        assertEquals(new BigDecimal("60"), result.analysis().spent());
        assertEquals(2, result.analysis().categories().size());
        assertEquals("Fuel", result.analysis().categories().get(0).name());
        assertEquals(new BigDecimal("50"),
                result.analysis().categories().get(0).spent());
    }

    @Test
    void calculatesUtilizationPercentage() {
        var expenses = mock(ExpenseService.class);
        var date = LocalDate.of(2024, 3, 1);

        when(expenses.between(date, date)).thenReturn(List.of(
                expense("Fuel", "25")
        ));

        var result = new BudgetReportService(expenses)
                .report(new ReportPeriod(date, date), new BigDecimal("200"));

        assertEquals(new BigDecimal("12.50"),
                result.analysis().utilizationPercent());
    }

    @Test
    void supportsOverspendingWithNegativeRemainingBalance() {
        var expenses = mock(ExpenseService.class);
        var date = LocalDate.of(2024, 4, 1);

        when(expenses.between(date, date)).thenReturn(List.of(
                expense("Equipment", "150")
        ));

        var result = new BudgetReportService(expenses)
                .report(new ReportPeriod(date, date), new BigDecimal("100"));

        assertEquals(new BigDecimal("-50"), result.analysis().remaining());
        assertEquals(new BigDecimal("150.00"),
                result.analysis().utilizationPercent());
    }

    @Test
    void preservesRequestedReportingPeriod() {
        var expenses = mock(ExpenseService.class);
        var from = LocalDate.of(2024, 5, 1);
        var to = LocalDate.of(2024, 5, 31);

        when(expenses.between(from, to)).thenReturn(List.of());

        var result = new BudgetReportService(expenses)
                .report(new ReportPeriod(from, to), new BigDecimal("100"));

        assertEquals(from, result.period().from());
        assertEquals(to, result.period().to());
        verify(expenses).between(from, to);
    }

    @Test
    void rejectsInvalidExpenseData() {
        var expenses = mock(ExpenseService.class);
        var date = LocalDate.of(2024, 6, 1);

        when(expenses.between(date, date)).thenReturn(List.of(
                expense(" ", "10")
        ));

        assertThrows(IllegalArgumentException.class,
                () -> new BudgetReportService(expenses)
                        .report(new ReportPeriod(date, date), new BigDecimal("100")));
    }

    private Expense expense(String category, String amount) {
        var row = new Expense();
        row.setCategory(category);
        row.setAmount(new BigDecimal(amount));
        return row;
    }
}

