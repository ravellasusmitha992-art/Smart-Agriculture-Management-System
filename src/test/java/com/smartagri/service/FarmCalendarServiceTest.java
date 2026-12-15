package com.smartagri.service;
import com.smartagri.model.Crop;
import com.smartagri.model.FarmTask;
import com.smartagri.repo.CropRepository;
import com.smartagri.repo.FarmTaskRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class FarmCalendarServiceTest {
    @Test void combinesValidRecordsFromBothRegisters() {
        var crops=mock(CropRepository.class); var tasks=mock(FarmTaskRepository.class);
        when(crops.findAll()).thenReturn(List.of(new Crop("Rice","Kharif","2024-01-01","Growing","Farmer")));
        when(tasks.findAll()).thenReturn(List.of(new FarmTask("Inspect","Worker","2024-01-02","High","Pending"),new FarmTask("Legacy","Worker","bad","Low","Pending")));
        var result=new FarmCalendarService(crops,tasks).calendar(new ReportPeriod(LocalDate.of(2024,1,1),LocalDate.of(2024,1,2)),false);
        assertEquals(List.of("Rice","Inspect"),result.events().stream().map(FarmCalendar.Event::title).toList());
    }
}
