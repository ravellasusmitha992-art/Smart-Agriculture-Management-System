package com.smartagri.service;
import com.smartagri.model.Expense;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class RegisterExportServiceTest {
    @Test void exportsDateFilteredExpensesWithSafeText() {
        var expenses=mock(ExpenseService.class); var harvests=mock(HarvestService.class); var day=LocalDate.of(2024,1,1);
        var row=new Expense(); row.setExpenseDate(day); row.setCategory("Fuel"); row.setDescription("=1+1"); row.setAmount(new BigDecimal("20.00"));
        when(expenses.between(day,day)).thenReturn(List.of(row));
        var csv=new RegisterExportService(expenses,harvests).expenses(new ReportPeriod(day,day));
        assertTrue(csv.contains("\"'=1+1\"")); assertTrue(csv.contains("\"20.00\"")); verify(expenses).between(day,day);
    }
}
