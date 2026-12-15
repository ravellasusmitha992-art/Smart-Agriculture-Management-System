package com.smartagri.service;
import com.smartagri.model.*;
import com.smartagri.repo.EquipmentServiceJobRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaintenanceServiceTest {
    private final EquipmentService equipment=mock(EquipmentService.class);
    private final EquipmentServiceJobRepository jobs=mock(EquipmentServiceJobRepository.class);
    private final MaintenanceService service=new MaintenanceService(equipment,jobs);
    @Test void schedulesWork(){
        when(equipment.find(1L)).thenReturn(new FarmEquipment("A","Pump","",FarmEquipment.Status.AVAILABLE));
        when(jobs.save(any())).thenAnswer(call->call.getArgument(0));
        var job=service.schedule(1L,LocalDate.now().plusDays(7),"Replace filter");assertEquals("Replace filter",job.getDescription());assertEquals(1L,job.getEquipmentId());
    }
    @Test void rejectsRetiredEquipment(){when(equipment.find(1L)).thenReturn(new FarmEquipment("A","Pump","",FarmEquipment.Status.RETIRED));assertThrows(IllegalArgumentException.class,()->service.schedule(1L,LocalDate.now(),"Repair"));verifyNoInteractions(jobs);}
    @Test void recordsActualCost(){
        var job=new EquipmentServiceJob(1L,LocalDate.now(),"Repair");when(jobs.findByIdAndEquipmentId(2L,1L)).thenReturn(java.util.Optional.of(job));
        service.complete(1L,2L,LocalDate.now(),new java.math.BigDecimal("125.50"),"Replaced part");
        assertEquals("Completed",job.getStatus());assertEquals(new java.math.BigDecimal("125.50"),job.getActualCost());
        assertThrows(IllegalArgumentException.class,()->service.cancel(1L,2L));
    }
    @Test void rejectsNegativeCost(){assertThrows(IllegalArgumentException.class,()->service.complete(1L,2L,LocalDate.now(),java.math.BigDecimal.valueOf(-1),""));verifyNoInteractions(jobs);}
    @Test void cancelsPendingJob(){var job=new EquipmentServiceJob(1L,LocalDate.now(),"Repair");when(jobs.findByIdAndEquipmentId(2L,1L)).thenReturn(java.util.Optional.of(job));service.cancel(1L,2L);assertFalse(job.isPending());assertEquals("Cancelled",job.getStatus());}
    @Test void dateRequired(){assertThrows(IllegalArgumentException.class,()->service.schedule(1L,null,"Repair"));verifyNoInteractions(equipment,jobs);}
}
