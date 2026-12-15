package com.smartagri.service;
import com.smartagri.model.FarmSale;
import com.smartagri.model.Expense;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class SalesReportServiceTest {
    @Test void usesSamePeriodForBothRegisters(){
        var sales=mock(FarmSaleService.class);var expenses=mock(ExpenseService.class);
        var day=LocalDate.of(2020,1,1);var period=new ReportPeriod(day,day);
        var cost=new Expense();cost.setAmount(new BigDecimal("5.00"));
        when(sales.list(period)).thenReturn(List.of(new FarmSale("Rice","Mill",day,BigDecimal.TEN,BigDecimal.ONE)));
        when(expenses.between(day,day)).thenReturn(List.of(cost));
        assertEquals(new BigDecimal("5.00"),new SalesReportService(sales,expenses).report(period).operatingSurplus());
        verify(sales).list(period);verify(expenses).between(day,day);
    }
}
