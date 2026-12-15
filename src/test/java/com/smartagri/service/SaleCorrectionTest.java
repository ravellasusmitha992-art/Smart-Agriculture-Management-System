package com.smartagri.service;
import com.smartagri.model.FarmSale;
import com.smartagri.repo.FarmSaleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class SaleCorrectionTest {
    @Test void correctsManagedRecordAndRecalculatesRevenue(){
        var repo=mock(FarmSaleRepository.class);
        var date=LocalDate.of(2020,1,1);
        var sale=new FarmSale("Rice","Mill",date,BigDecimal.ONE,BigDecimal.TEN);
        when(repo.findById(1L)).thenReturn(Optional.of(sale));
        var result=new FarmSaleService(repo).revise(1L,new SaleInput("Rice","New buyer",date,BigDecimal.TEN,BigDecimal.TEN));
        assertSame(sale,result);
        assertEquals("New buyer",result.getBuyer());
        assertEquals(new BigDecimal("100.00"),result.getRevenue());
    }
    @Test void missingRecordIsRejected(){
        var repo=mock(FarmSaleRepository.class);
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class,()->new FarmSaleService(repo).find(1L));
    }
}
