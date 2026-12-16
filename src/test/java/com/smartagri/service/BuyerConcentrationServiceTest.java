package com.smartagri.service;

import com.smartagri.model.FarmSale;
import com.smartagri.repo.FarmSaleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuyerConcentrationServiceTest {

    @Mock
    private FarmSaleRepository repository;

    @InjectMocks
    private BuyerConcentrationService service;

    @Test
    void reportUsesRequestedDateRangeAndCalculatesBuyerRevenue() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 1, 31);
        ReportPeriod period = new ReportPeriod(from, to);

        List<FarmSale> sales = List.of(
            new FarmSale("Rice", "Mill", from,
                new BigDecimal("10"), new BigDecimal("30")),
            new FarmSale("Wheat", "Shop", to,
                new BigDecimal("5"), new BigDecimal("20"))
        );

        when(repository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(from, to))
            .thenReturn(sales);

        BuyerConcentration.Result result = service.report(period);

        assertEquals(new BigDecimal("400.00"), result.totalRevenue());
        assertEquals(2, result.buyers().size());
        assertEquals("Mill", result.buyers().get(0).name());
        assertEquals(new BigDecimal("300.00"), result.buyers().get(0).revenue());
        assertEquals("Shop", result.buyers().get(1).name());
        assertEquals(new BigDecimal("100.00"), result.buyers().get(1).revenue());

        verify(repository).findBySaleDateBetweenOrderBySaleDateDescIdDesc(from, to);
    }

    @Test
    void reportReturnsZeroConcentrationWhenNoSalesExist() {
        LocalDate from = LocalDate.of(2026, 2, 1);
        LocalDate to = LocalDate.of(2026, 2, 28);
        ReportPeriod period = new ReportPeriod(from, to);

        when(repository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(from, to))
            .thenReturn(List.of());

        BuyerConcentration.Result result = service.report(period);

        assertEquals(BigDecimal.ZERO, result.totalRevenue());
        assertTrue(result.buyers().isEmpty());
        assertEquals(new BigDecimal("0.00"), result.concentrationIndex());
    }
}
