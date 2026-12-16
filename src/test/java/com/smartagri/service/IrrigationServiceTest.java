package com.smartagri.service;

import com.smartagri.model.Irrigation;
import com.smartagri.repo.IrrigationRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IrrigationServiceTest {

    private final IrrigationRepository repository = mock(IrrigationRepository.class);
    private final IrrigationService service = new IrrigationService(repository);

    @Test
    void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now(), new BigDecimal("-1"), 30));
        verifyNoInteractions(repository);
    }

    @Test
    void savesAndTotalsRecords() {
        when(repository.save(any(Irrigation.class))).thenAnswer(call -> call.getArgument(0));
        var record = service.save(null, "North field", LocalDate.now(), new BigDecimal("12.50"), 30);
        assertEquals(new BigDecimal("25.00"), service.total(List.of(record, record)));
    }

    @Test
    void emptyTotalIsZero() {
        assertEquals(BigDecimal.ZERO, service.total(List.of()));
    }

    @Test
    void listsRecordsInRepositoryOrder() {
        List<Irrigation> records = List.of(new Irrigation(), new Irrigation());
        when(repository.findAllByOrderByWateringDateDescIdDesc()).thenReturn(records);

        assertSame(records, service.list());
    }

    @Test
    void retrievesRecordsBetweenDates() {
        LocalDate from = LocalDate.now().minusDays(10);
        LocalDate to = LocalDate.now();
        List<Irrigation> records = List.of(new Irrigation());
        when(repository.findByWateringDateBetweenOrderByWateringDateDescIdDesc(from, to))
                .thenReturn(records);

        assertSame(records, service.between(from, to));
    }

    @Test
    void getsExistingRecord() {
        Irrigation record = new Irrigation();
        when(repository.findById(1L)).thenReturn(Optional.of(record));

        assertSame(record, service.get(1L));
    }

    @Test
    void throwsWhenRecordDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class, () -> service.get(99L));
    }

    @Test
    void rejectsNullWateringDate() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", null, new BigDecimal("10.00"), 30));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsFutureWateringDate() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now().plusDays(1),
                        new BigDecimal("10.00"), 30));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsZeroWaterUsage() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now(), BigDecimal.ZERO, 30));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsWaterUsageWithMoreThanTwoDecimalPlaces() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now(),
                        new BigDecimal("10.123"), 30));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsWaterUsageAboveMaximumLimit() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now(),
                        new BigDecimal("1000000000000.00"), 30));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsInvalidDuration() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now(),
                        new BigDecimal("10.00"), 0));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsDurationAboveTwentyFourHours() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "North field", LocalDate.now(),
                        new BigDecimal("10.00"), 1441));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsBlankFieldName() {
        assertThrows(IllegalArgumentException.class, () ->
                service.save(null, "   ", LocalDate.now(),
                        new BigDecimal("10.00"), 30));
        verifyNoInteractions(repository);
    }

    @Test
    void updatesExistingIrrigationRecord() {
        Irrigation existing = new Irrigation();
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Irrigation.class))).thenAnswer(call -> call.getArgument(0));

        Irrigation updated = service.save(5L, "South Field", LocalDate.now(),
                new BigDecimal("75.50"), 60);

        assertSame(existing, updated);
        assertEquals("South Field", updated.getFieldName());
        assertEquals(new BigDecimal("75.50"), updated.getLitres());
        assertEquals(60, updated.getDurationMinutes());
        verify(repository).save(existing);
    }

    @Test
    void deletesExistingRecord() {
        Irrigation existing = new Irrigation();
        when(repository.findById(7L)).thenReturn(Optional.of(existing));

        service.delete(7L);

        verify(repository).delete(existing);
    }
}
