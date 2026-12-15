package com.smartagri.service;
import com.smartagri.model.FarmTask;
import com.smartagri.model.Irrigation;
import com.smartagri.model.Expense;
import com.smartagri.repo.FarmTaskRepository;
import com.smartagri.repo.InventoryRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class OperationsReportServiceTest {
    private final IrrigationService irrigation = mock(IrrigationService.class);
    private final ExpenseService expenses = mock(ExpenseService.class);
    private final FarmTaskRepository tasks = mock(FarmTaskRepository.class);
    private final InventoryRepository inventory = mock(InventoryRepository.class);
    private final OperationsReportService service = new OperationsReportService(irrigation, expenses, tasks, inventory);
    @Test void rejectsReversedRange() { assertThrows(IllegalArgumentException.class, () -> service.summarize(LocalDate.of(2026,2,1), LocalDate.of(2026,1,1))); }
    @Test void includesBothBoundaries() { var from=LocalDate.of(2026,1,1); var to=from.plusDays(4); assertTrue(OperationsReportService.within(from,from,to)); assertTrue(OperationsReportService.within(to,from,to)); assertFalse(OperationsReportService.within(to.plusDays(1),from,to)); }
    @Test void excludesCompletedAndInvalidTasks() { var date=LocalDate.of(2026,1,2); assertFalse(OperationsReportService.overdue(new FarmTask("a","b","2026-01-01","High","Completed"),date)); assertFalse(OperationsReportService.overdue(new FarmTask("a","b","bad","High","Pending"),date)); assertTrue(OperationsReportService.overdue(new FarmTask("a","b","2026-01-01","High","Pending"),date)); }
    @Test void filtersPersistedRowsBeforeSumming() {
        var date=LocalDate.of(2026,1,2); var inside=new Irrigation(); inside.setWateringDate(date); inside.setLitres(new BigDecimal("10")); var outside=new Irrigation(); outside.setWateringDate(date.minusDays(3)); outside.setLitres(new BigDecimal("80"));
        var cost=new Expense(); cost.setExpenseDate(date); cost.setAmount(new BigDecimal("20"));
        when(irrigation.list()).thenReturn(List.of(inside,outside)); when(expenses.list()).thenReturn(List.of(cost)); when(irrigation.total(List.of(inside))).thenReturn(new BigDecimal("10")); when(expenses.total(List.of(cost))).thenReturn(new BigDecimal("20"));
        var report=service.summarize(date,date); assertEquals(1,report.irrigationRecords()); assertEquals(new BigDecimal("10"),report.waterLitres()); assertEquals(new BigDecimal("20"),report.totalExpenses());
    }
}
