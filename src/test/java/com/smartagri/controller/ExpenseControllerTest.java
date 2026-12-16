package com.smartagri.controller;

import com.smartagri.model.Expense;
import com.smartagri.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.ui.ConcurrentModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseControllerTest {
    private final ExpenseService service = mock(ExpenseService.class);
    private final ExpenseController controller = new ExpenseController(service);

    @Test void listsExpensesAndCalculatesTotal() {
        var records = List.<Expense>of();
        var total = new BigDecimal("0.00");
        when(service.list()).thenReturn(records);
        when(service.total(records)).thenReturn(total);
        Model model = new ConcurrentModel();

        assertEquals("expenses", controller.list(null, model));
        assertSame(records, model.getAttribute("items"));
        assertEquals(total, model.getAttribute("total"));
        assertNull(model.getAttribute("editing"));
    }

    @Test void loadsExpenseForEditing() {
        var expense = mock(Expense.class);
        var records = List.<Expense>of();
        when(service.list()).thenReturn(records);
        when(service.total(records)).thenReturn(BigDecimal.ZERO);
        when(service.get(7L)).thenReturn(expense);
        Model model = new ConcurrentModel();

        assertEquals("expenses", controller.list(7L, model));
        assertSame(expense, model.getAttribute("editing"));
        verify(service).get(7L);
    }

    @Test void savesNewExpenseAndRedirects() {
        var date = LocalDate.of(2026, 12, 10);
        var amount = new BigDecimal("1250.50");

        assertEquals("redirect:/expenses",
                controller.save(null, "Seeds purchase", date, amount, "FARM_INPUTS"));
        verify(service).save(null, "Seeds purchase", date, amount, "FARM_INPUTS");
    }

    @Test void updatesExistingExpenseAndRedirects() {
        var date = LocalDate.of(2026, 12, 10);
        var amount = new BigDecimal("950.00");

        assertEquals("redirect:/expenses",
                controller.save(5L, "Fertilizer", date, amount, "FARM_INPUTS"));
        verify(service).save(5L, "Fertilizer", date, amount, "FARM_INPUTS");
    }

    @Test void deletesExpenseAndRedirects() {
        assertEquals("redirect:/expenses", controller.delete(9L));
        verify(service).delete(9L);
    }

    @Test void propagatesSaveFailure() {
        var date = LocalDate.of(2026, 12, 10);
        var amount = new BigDecimal("-10.00");
        doThrow(new IllegalArgumentException("Invalid amount"))
                .when(service).save(null, "Invalid expense", date, amount, "OTHER");

        assertThrows(IllegalArgumentException.class,
                () -> controller.save(null, "Invalid expense", date, amount, "OTHER"));
    }

    @Test void propagatesDeleteFailure() {
        doThrow(new IllegalArgumentException("Expense not found"))
                .when(service).delete(99L);

        assertThrows(IllegalArgumentException.class, () -> controller.delete(99L));
    }
}
