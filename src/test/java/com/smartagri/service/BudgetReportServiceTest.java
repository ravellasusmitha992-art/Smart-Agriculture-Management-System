package com.smartagri.service;
import com.smartagri.model.Expense;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class BudgetReportServiceTest {
    @Test void calculatesBalanceFromSelectedExpenses() {
        var expenses=mock(ExpenseService.class); var date=LocalDate.of(2024,1,1);
        var row=new Expense(); row.setCategory("Fuel"); row.setAmount(new BigDecimal("25"));
        when(expenses.between(date,date)).thenReturn(List.of(row));
        var result=new BudgetReportService(expenses).report(new ReportPeriod(date,date),new BigDecimal("100"));
        assertEquals(new BigDecimal("75"),result.analysis().remaining()); verify(expenses).between(date,date);
    }
}
