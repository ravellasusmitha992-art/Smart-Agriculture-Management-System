package com.smartagri.service;
import com.smartagri.model.FarmField;
import com.smartagri.repo.FarmFieldRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FarmFieldServiceTest {
    private final FarmFieldRepository repository=mock(FarmFieldRepository.class);
    private final FarmFieldService service=new FarmFieldService(repository);
    private FieldInput input(String code){return new FieldInput(code,"North field","Guntur",new BigDecimal("2.50"),"");}
    @Test void normalizesCode(){assertEquals("NORTH-1",input(" north-1 ").code());}
    @Test void rejectsInvalidArea(){assertThrows(IllegalArgumentException.class,()->new FieldInput("A","Field","",BigDecimal.ZERO,""));}
    @Test void rejectsDuplicate(){when(repository.existsByCode("A")).thenReturn(true);assertThrows(IllegalArgumentException.class,()->service.create(input("A")));verify(repository,never()).save(any());}
    @Test void cannotRenameCode(){when(repository.findById(1L)).thenReturn(Optional.of(new FarmField("A","Field","",BigDecimal.ONE,"")));assertThrows(IllegalArgumentException.class,()->service.update(1L,input("B")));}
    @Test void searchesCodeOrName(){service.list("north");verify(repository).findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderByCodeAsc("north","north");}
}
