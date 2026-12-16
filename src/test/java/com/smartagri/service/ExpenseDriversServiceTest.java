package com.smartagri.service;

import com.smartagri.model.Expense;
import com.smartagri.repo.ExpenseRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseDriversServiceTest {

    private final ExpenseRepository repository = mock(ExpenseRepository.class);
    private final ExpenseDriversService service = new ExpenseDriversService(repository);

    private Expense expense(String category, LocalDate date, String amount) {
        var expense = new Expense();
        expense.setCategory(category);
        expense.setExpenseDate(date);
        expense.setAmount(new BigDecimal(amount));
        return expense;
    }

    @Test
    void buildsReportFromRepositoryExpenses() {
        var from = LocalDate.of(2025, 1, 1);
        var to = LocalDate.of(2025, 1, 4);
        var period = new ReportPeriod(from, to);

        when(repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to))
            .thenReturn(List.of(
                expense("Fuel", from, "100"),
                expense("Fuel", to, "150")
            ));

        var result = service.report(period);

        assertEquals(LocalDate.of(2025, 1, 2), result.splitDate());
        assertEquals(1, result.categories().size());
        assertEquals("Fuel", result.categories().get(0).category());
        assertEquals(new BigDecimal("100"), result.categories().get(0).firstHalf());
        assertEquals(new BigDecimal("150"), result.categories().get(0).secondHalf());
        verify(repository).findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to);
    }

    @Test
    void returnsEmptyReportWhenNoExpensesExist() {
        var from = LocalDate.of(2025, 2, 1);
        var to = LocalDate.of(2025, 2, 2);
        when(repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to))
            .thenReturn(List.of());

        var result = service.report(new ReportPeriod(from, to));

        assertTrue(result.categories().isEmpty());
        assertEquals(LocalDate.of(2025, 2, 1), result.splitDate());
    }

    @Test
    void groupsCategoriesIgnoringCase() {
        var from = LocalDate.of(2025, 3, 1);
        var to = LocalDate.of(2025, 3, 2);
        when(repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to))
            .thenReturn(List.of(
                expense("Seeds", from, "20"),
                expense("seeds", to, "30")
            ));

        var result = service.report(new ReportPeriod(from, to));

        assertEquals(1, result.categories().size());
        assertEquals(new BigDecimal("20"), result.categories().get(0).firstHalf());
        assertEquals(new BigDecimal("30"), result.categories().get(0).secondHalf());
    }

    @Test
    void preservesRequestedReportingPeriodInRepositoryQuery() {
        var from = LocalDate.of(2025, 4, 5);
        var to = LocalDate.of(2025, 4, 20);
        when(repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to))
            .thenReturn(List.of());

        service.report(new ReportPeriod(from, to));

        verify(repository, times(1))
            .findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to);
        verifyNoMoreInteractions(repository);
    }
}
