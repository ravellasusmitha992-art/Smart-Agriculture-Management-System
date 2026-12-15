package com.smartagri.service;
import com.smartagri.model.Irrigation;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class WaterReportServiceTest {
    @Test void readsOnlySelectedPeriod() {
        var service=mock(IrrigationService.class); var day=LocalDate.of(2024,1,1);
        var row=new Irrigation(); row.setFieldName("A"); row.setLitres(new BigDecimal("20")); row.setDurationMinutes(10);
        when(service.between(day,day)).thenReturn(List.of(row));
        var report=new WaterReportService(service).report(new ReportPeriod(day,day));
        assertEquals(new BigDecimal("20"),report.totalLitres()); assertEquals(new BigDecimal("2.00"),report.fields().get(0).litresPerMinute());
        verify(service).between(day,day);
    }
}
