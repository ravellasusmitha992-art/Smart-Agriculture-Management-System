package com.smartagri.service;
import com.smartagri.model.*;
import com.smartagri.repo.PlantingPlanRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlantingPlanServiceTest {
    private final FarmFieldService fields=mock(FarmFieldService.class);
    private final PlantingPlanRepository repository=mock(PlantingPlanRepository.class);
    private final PlantingPlanService service=new PlantingPlanService(fields,repository);
    private final LocalDate today=LocalDate.now();
    @Test void rejectsHarvestBeforePlanting(){assertThrows(IllegalArgumentException.class,()->service.schedule(1L,"Rice",today,today));verifyNoInteractions(fields,repository);}
    @Test void confirmsActualDate(){
        when(fields.find(1L)).thenReturn(new FarmField("A","Field","",BigDecimal.ONE,""));
        var plan=new PlantingPlan(1L,"Rice",today,today.plusDays(90));when(repository.findByIdAndFieldId(2L,1L)).thenReturn(Optional.of(plan));
        service.planted(1L,2L,today);assertEquals(today,plan.getActualPlanting());assertEquals(PlantingPlan.Status.PLANTED,plan.getStatus());
        assertThrows(IllegalArgumentException.class,()->service.cancel(1L,2L));
    }
    @Test void preventsCrossFieldCancellation(){assertThrows(java.util.NoSuchElementException.class,()->service.cancel(9L,2L));verify(repository).findByIdAndFieldId(2L,9L);}
}
