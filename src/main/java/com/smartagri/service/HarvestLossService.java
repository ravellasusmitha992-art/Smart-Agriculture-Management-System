package com.smartagri.service;
import com.smartagri.repo.HarvestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class HarvestLossService {
    private final HarvestRepository repository;

    public HarvestLossService(HarvestRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public HarvestLoss.Result report(ReportPeriod period) {
        return HarvestLoss.calculate(repository.findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(period.from(),period.to()).stream().map(h->new HarvestLoss.Entry(h.getFieldName(),h.getTotalKg(),h.getRejectedKg())).toList());
    }
}
