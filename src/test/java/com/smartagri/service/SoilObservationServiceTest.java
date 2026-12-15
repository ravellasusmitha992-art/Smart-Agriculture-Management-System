package com.smartagri.service;
import com.smartagri.repo.SoilObservationRepository;
import com.smartagri.model.SoilObservation;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class SoilObservationServiceTest {
    private final SoilObservationRepository repository=mock(SoilObservationRepository.class);
    private final SoilObservationService service=new SoilObservationService(repository);
    @Test void persistsReading(){when(repository.save(any(SoilObservation.class))).thenAnswer(call->call.getArgument(0));var row=service.record(new SoilReading("North",LocalDate.now(),new BigDecimal("6.50"),null,"Lab sample"));assertEquals("North",row.getFieldName());assertEquals(new BigDecimal("6.50"),row.getPh());}
    @Test void usesInclusiveRange(){var date=LocalDate.of(2026,1,1);service.list(new ReportPeriod(date,date));verify(repository).findBySampleDateBetweenOrderBySampleDateDescIdDesc(date,date);}
    @Test void rejectsMissingDelete(){when(repository.findById(5L)).thenReturn(Optional.empty());assertThrows(java.util.NoSuchElementException.class,()->service.delete(5L));verify(repository,never()).delete(any());}
}
