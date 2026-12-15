package com.smartagri.service;
import com.smartagri.model.FarmEquipment;
import com.smartagri.repo.FarmEquipmentRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipmentServiceTest {
    private final FarmEquipmentRepository repository=mock(FarmEquipmentRepository.class);
    private final EquipmentService service=new EquipmentService(repository);
    @Test void rejectsDuplicateCode(){when(repository.existsByAssetCode("PUMP-1")).thenReturn(true);assertThrows(IllegalArgumentException.class,()->service.save(null,"pump-1","Pump","",FarmEquipment.Status.AVAILABLE));verify(repository,never()).save(any());}
    @Test void updatesCondition(){var asset=new FarmEquipment("A","Pump","Shed",FarmEquipment.Status.AVAILABLE);when(repository.findById(1L)).thenReturn(Optional.of(asset));service.save(1L,"A","Pump","North",FarmEquipment.Status.OUT_OF_SERVICE);assertEquals(FarmEquipment.Status.OUT_OF_SERVICE,asset.getStatus());assertEquals("North",asset.getLocation());}
    @Test void filtersRetired(){service.list(FarmEquipment.Status.RETIRED);verify(repository).findByStatusOrderByAssetCodeAsc(FarmEquipment.Status.RETIRED);}
}
