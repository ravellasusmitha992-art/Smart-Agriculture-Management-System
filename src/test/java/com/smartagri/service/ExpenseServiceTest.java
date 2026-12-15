package com.smartagri.service;
import com.smartagri.model.Expense;
import com.smartagri.repo.ExpenseRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ExpenseServiceTest {
    private final ExpenseRepository repository = mock(ExpenseRepository.class);
    private final ExpenseService service = new ExpenseService(repository);
    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> service.save(null, "North field", LocalDate.now(), new BigDecimal("-1"), "Seeds"));
        verifyNoInteractions(repository);
    }
    @Test void savesAndTotalsRecords() {
        when(repository.save(any(Expense.class))).thenAnswer(call -> call.getArgument(0));
        var record = service.save(null, "North field", LocalDate.now(), new BigDecimal("12.50"), "Seeds");
        assertEquals(new BigDecimal("25.00"), service.total(List.of(record, record)));
    }
    @Test void emptyTotalIsZero() { assertEquals(BigDecimal.ZERO, service.total(List.of())); }
}
