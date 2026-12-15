package com.smartagri.service;
import com.smartagri.model.Harvest;
import com.smartagri.repo.HarvestRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class HarvestServiceTest {
    private final HarvestRepository repo = mock(HarvestRepository.class);
    private final HarvestService service = new HarvestService(repo);
    private final LocalDate date = LocalDate.of(2020,1,2);
    @Test void rejectsExcessLoss() {
        assertThrows(IllegalArgumentException.class, () -> service.record("Rice","A",date,BigDecimal.ONE,BigDecimal.TEN));
        verifyNoInteractions(repo);
    }
    @Test void correctsExistingBatchWithoutInsertingNewRecord() {
        var batch=new Harvest("Rice","A",date,new BigDecimal("50"),new BigDecimal("3"));
        when(repo.findById(7L)).thenReturn(java.util.Optional.of(batch));
        when(repo.save(batch)).thenReturn(batch);
        assertSame(batch,service.save(7L,"Rice","A",date,new BigDecimal("45"),new BigDecimal("5")));
        assertEquals(new BigDecimal("40"),batch.getMarketableKg()); verify(repo).save(batch);
    }
    @Test void deletesSelectedBatch() {
        var batch=new Harvest("Rice","A",date,new BigDecimal("50"),BigDecimal.ZERO);
        when(repo.findById(7L)).thenReturn(java.util.Optional.of(batch));
        assertEquals(date,service.delete(7L)); verify(repo).delete(batch);
    }
    @Test void calculatesMarketableYield() {
        when(repo.findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(date,date)).thenReturn(List.of(new Harvest("Rice","A",date,new BigDecimal("50"),new BigDecimal("3"))));
        assertEquals(new BigDecimal("47"),service.register(new ReportPeriod(date,date)).marketableKg());
    }
}
