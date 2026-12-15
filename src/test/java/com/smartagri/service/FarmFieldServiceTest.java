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
    @Test void separatesArchivedFields(){
        var first=new FarmField("A","Active","",BigDecimal.ONE,"");
        var second=new FarmField("B","Retired","",BigDecimal.ONE,"");
        second.archive();
        when(repository.findAllByOrderByCodeAsc()).thenReturn(java.util.List.of(first,second));
        assertEquals(java.util.List.of(first),service.list("",false));
        assertEquals(java.util.List.of(second),service.list("",true));
    }
    @Test void restoresField(){
        var field=new FarmField("A","Field","",BigDecimal.ONE,"");field.archive();
        when(repository.findById(1L)).thenReturn(Optional.of(field));
        service.setArchived(1L,false);assertFalse(field.isArchived());
    }
    @Test void searchesCodeOrName(){service.list("north");verify(repository).findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderByCodeAsc("north","north");}
}
