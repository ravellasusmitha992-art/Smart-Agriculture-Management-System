package com.smartagri.service;

import com.smartagri.model.Expense;
import com.smartagri.model.FarmSale;
import com.smartagri.repo.ExpenseRepository;
import com.smartagri.repo.FarmSaleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MonthlyCashServiceTest {

    @Mock
    private FarmSaleRepository salesRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private MonthlyCashService service;

    @Test
    void reportCombinesSalesAndExpensesAcrossMonths() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 3, 31);
        ReportPeriod period = new ReportPeriod(from, to);

        when(salesRepository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(from, to))
            .thenReturn(List.of(
                new FarmSale("Rice", "Buyer A", LocalDate.of(2026, 1, 10),
                    new BigDecimal("10"), new BigDecimal("30")),
                new FarmSale("Wheat", "Buyer B", LocalDate.of(2026, 3, 15),
                    new BigDecimal("5"), new BigDecimal("20"))
            ));

        Expense expense = new Expense();
        expense.setDescription("Seeds");
        expense.setExpenseDate(LocalDate.of(2026, 2, 10));
        expense.setAmount(new BigDecimal("50"));
        expense.setCategory("Farming");

        when(expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to))
            .thenReturn(List.of(expense));

        MonthlyCash.Result result = service.report(period);

        assertEquals(3, result.months().size());

        assertEquals(YearMonth.of(2026, 1), result.months().get(0).month());
        assertEquals(new BigDecimal("300.00"), result.months().get(0).revenue());
        assertEquals(new BigDecimal("300.00"), result.months().get(0).net());

        assertEquals(YearMonth.of(2026, 2), result.months().get(1).month());
        assertEquals(new BigDecimal("50"), result.months().get(1).expenses());
        assertEquals(new BigDecimal("-50"), result.months().get(1).net());

        assertEquals(YearMonth.of(2026, 3), result.months().get(2).month());
        assertEquals(new BigDecimal("100.00"), result.months().get(2).revenue());

        assertEquals(new BigDecimal("350.00"), result.netTotal());

        verify(salesRepository)
            .findBySaleDateBetweenOrderBySaleDateDescIdDesc(from, to);
        verify(expenseRepository)
            .findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to);
    }

    @Test
    void reportIncludesEmptyMonthsWhenRepositoriesReturnNoRecords() {
        LocalDate from = LocalDate.of(2026, 4, 1);
        LocalDate to = LocalDate.of(2026, 6, 30);
        ReportPeriod period = new ReportPeriod(from, to);

        when(salesRepository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(from, to))
            .thenReturn(List.of());
        when(expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to))
            .thenReturn(List.of());

        MonthlyCash.Result result = service.report(period);

        assertEquals(3, result.months().size());
        assertTrue(result.months().stream()
            .allMatch(month -> month.revenue().signum() == 0
                && month.expenses().signum() == 0
                && month.net().signum() == 0));
        assertEquals(BigDecimal.ZERO, result.netTotal());
    }
}
