package com.smartagri.service;
import com.smartagri.model.FarmField;
import com.smartagri.model.FieldActivity;
import com.smartagri.repo.FieldActivityRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FieldActivityServiceTest {
    private final FarmFieldService fields=mock(FarmFieldService.class);
    private final FieldActivityRepository repository=mock(FieldActivityRepository.class);
    private final FieldActivityService service=new FieldActivityService(fields,repository);
    @Test void recordsWork(){
        when(fields.find(1L)).thenReturn(new FarmField("A","Field","",BigDecimal.ONE,""));
        when(repository.save(any())).thenAnswer(call->call.getArgument(0));
        FieldActivity result=service.record(1L,LocalDate.now(),"Sowing","Worker","Seeded rice");
        assertEquals("Sowing",result.getKind());assertEquals(1L,result.getFieldId());
    }
    @Test void rejectsRetiredField(){
        var field=new FarmField("A","Field","",BigDecimal.ONE,"");field.archive();when(fields.find(1L)).thenReturn(field);
        assertThrows(IllegalArgumentException.class,()->service.record(1L,LocalDate.now(),"Inspection","Worker","Check"));verifyNoInteractions(repository);
    }
    @Test void rejectsFutureWork(){assertThrows(IllegalArgumentException.class,()->service.record(1L,LocalDate.now().plusDays(1),"Inspection","Worker","Check"));verifyNoInteractions(fields,repository);}
    @Test void queriesRequestedDates(){var day=LocalDate.now();service.list(1L,new ReportPeriod(day,day));verify(repository).findByFieldIdAndActivityDateBetweenOrderByActivityDateDescIdDesc(1L,day,day);}
}
