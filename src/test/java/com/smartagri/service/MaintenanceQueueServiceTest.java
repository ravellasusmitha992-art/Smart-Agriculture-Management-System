package com.smartagri.service;
import com.smartagri.model.*;
import com.smartagri.repo.EquipmentServiceJobRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaintenanceQueueServiceTest {
    private final EquipmentService equipment=mock(EquipmentService.class);
    private final EquipmentServiceJobRepository jobs=mock(EquipmentServiceJobRepository.class);
    private final MaintenanceQueueService service=new MaintenanceQueueService(equipment,jobs);
    private final LocalDate day=LocalDate.of(2026,4,10);
    @Test void excludesCancelledAndMarksOverdue(){
        var asset=new FarmEquipment("A","Pump","",FarmEquipment.Status.RETIRED);ReflectionTestUtils.setField(asset,"id",1L);
        when(equipment.list(null)).thenReturn(List.of(asset));
        var overdue=new EquipmentServiceJob(1L,day.minusDays(2),"Repair");var cancelled=new EquipmentServiceJob(1L,day,"Inspect");cancelled.cancel();
        when(jobs.findByCompletedDateIsNullAndDueDateLessThanEqualOrderByDueDateAscIdAsc(day.plusDays(30))).thenReturn(List.of(overdue,cancelled));
        var result=service.due(day,30);assertEquals(1,result.size());assertTrue(result.get(0).overdue());assertTrue(result.get(0).retired());assertEquals(-2,result.get(0).daysUntilDue());
    }
    @Test void rejectsLongHorizon(){assertThrows(IllegalArgumentException.class,()->service.due(day,91));verifyNoInteractions(equipment,jobs);}
}
