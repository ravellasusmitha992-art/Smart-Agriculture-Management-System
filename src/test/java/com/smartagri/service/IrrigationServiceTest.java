package com.smartagri.service;
import com.smartagri.model.Irrigation;
import com.smartagri.repo.IrrigationRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class IrrigationServiceTest {
    private final IrrigationRepository repository = mock(IrrigationRepository.class);
    private final IrrigationService service = new IrrigationService(repository);
    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> service.save(null, "North field", LocalDate.now(), new BigDecimal("-1"), 30));
        verifyNoInteractions(repository);
    }
    @Test void savesAndTotalsRecords() {
        when(repository.save(any(Irrigation.class))).thenAnswer(call -> call.getArgument(0));
        var record = service.save(null, "North field", LocalDate.now(), new BigDecimal("12.50"), 30);
        assertEquals(new BigDecimal("25.00"), service.total(List.of(record, record)));
    }
    @Test void emptyTotalIsZero() { assertEquals(BigDecimal.ZERO, service.total(List.of())); }
}
