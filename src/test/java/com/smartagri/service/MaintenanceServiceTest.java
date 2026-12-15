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
    @Test void dateRequired(){assertThrows(IllegalArgumentException.class,()->service.schedule(1L,null,"Repair"));verifyNoInteractions(equipment,jobs);}
}
