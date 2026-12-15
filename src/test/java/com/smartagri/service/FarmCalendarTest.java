package com.smartagri.service;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FarmCalendarTest {
    @Test void ignoresInvalidLegacyDates() {
        assertTrue(FarmCalendar.parseDate("not a date").isEmpty());
        assertTrue(FarmCalendar.parseDate(null).isEmpty());
        assertEquals(LocalDate.of(2024,2,29),FarmCalendar.parseDate("2024-02-29").orElseThrow());
    }
    @Test void ordersEventsAndOmitsCompletedByDefault() {
        var date=LocalDate.of(2024,1,2);
        var task=new FarmCalendar.Event(1L,"Task","Inspect","A","Pending",date);
        var crop=new FarmCalendar.Event(2L,"Crop","Rice","B","Growing",date.minusDays(1));
        var done=new FarmCalendar.Event(3L,"Task","Water","A","Completed",date);
        var later=new FarmCalendar.Event(4L,"Crop","Wheat","C","Planned",date.plusDays(1));
        var period=new ReportPeriod(date.minusDays(1),date);
        assertEquals(List.of(crop,task),FarmCalendar.inPeriod(period,List.of(task,crop,done,later),false));
        assertEquals(3,FarmCalendar.inPeriod(period,List.of(task,crop,done,later),true).size());
    }
}
