package com.smartagri.service;
import com.smartagri.repo.HarvestRepository;
import com.smartagri.model.Harvest;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class YieldQualityServiceTest {
    @Test void usesRequestedPeriod(){
        var repo=mock(HarvestRepository.class);var day=LocalDate.of(2026,1,1);
        when(repo.findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(day,day)).thenReturn(List.of(new Harvest("Rice","North",day,BigDecimal.TEN,BigDecimal.ONE)));
        var rows=new YieldQualityService(repo).report(new ReportPeriod(day,day));
        assertEquals(new BigDecimal("10.00"),rows.get(0).rejectedPercent());
        verify(repo).findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(day,day);
    }
}
