package com.smartagri.service;

import com.smartagri.model.FarmTask;
import com.smartagri.repo.FarmTaskRepository;
import com.smartagri.repo.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Service
public class OperationsReportService {
    private final IrrigationService irrigation;
    private final ExpenseService expenses;
    private final FarmTaskRepository tasks;
    private final InventoryRepository inventory;

    public OperationsReportService(IrrigationService irrigation, ExpenseService expenses,
            FarmTaskRepository tasks, InventoryRepository inventory) {
        this.irrigation = irrigation;
        this.expenses = expenses;
        this.tasks = tasks;
        this.inventory = inventory;
    }

    public record Report(LocalDate from, LocalDate to, long irrigationRecords,
            BigDecimal waterLitres, long expenseRecords, BigDecimal totalExpenses,
            long overdueTasks, long lowStockItems) {}

    @Transactional(readOnly = true)
    public Report summarize(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Start date must be on or before end date");
        }
        var watering = irrigation.list().stream().filter(row -> within(row.getWateringDate(), from, to)).toList();
        var spending = expenses.list().stream().filter(row -> within(row.getExpenseDate(), from, to)).toList();
        long overdue = tasks.findAll().stream().filter(task -> overdue(task, to)).count();
        long low = inventory.findAll().stream().filter(row -> row.isLowStock()).count();
        return new Report(from, to, watering.size(), irrigation.total(watering), spending.size(),
                expenses.total(spending), overdue, low);
    }

    static boolean within(LocalDate date, LocalDate from, LocalDate to) {
        return date != null && !date.isBefore(from) && !date.isAfter(to);
    }

    static boolean overdue(FarmTask task, LocalDate asOf) {
        if ("Completed".equals(task.getStatus()) || task.getDueDate() == null) return false;
        try { return LocalDate.parse(task.getDueDate()).isBefore(asOf); }
        catch (DateTimeParseException ex) { return false; }
    }
}
