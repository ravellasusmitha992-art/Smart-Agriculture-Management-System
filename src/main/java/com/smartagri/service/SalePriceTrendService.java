package com.smartagri.service;
import com.smartagri.repo.FarmSaleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class SalePriceTrendService {
    private final FarmSaleRepository repository;

    public SalePriceTrendService(FarmSaleRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public SalePriceTrend.Result report(ReportPeriod period) {
        return SalePriceTrend.calculate(repository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(period.from(),period.to()).stream().map(s->new SalePriceTrend.Entry(s.getCropName(),s.getSaleDate(),s.getQuantityKg(),s.getPricePerKg())).toList());
    }
}
