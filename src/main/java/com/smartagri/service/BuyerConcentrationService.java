package com.smartagri.service;
import com.smartagri.repo.FarmSaleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class BuyerConcentrationService {
    private final FarmSaleRepository repository;

    public BuyerConcentrationService(FarmSaleRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public BuyerConcentration.Result report(ReportPeriod period) {
        return BuyerConcentration.calculate(repository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(period.from(),period.to()).stream().map(s->new BuyerConcentration.Entry(s.getBuyer(),s.getRevenue())).toList());
    }
}
