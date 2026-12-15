package com.smartagri.service;
import com.smartagri.repo.IrrigationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class IrrigationFlowService {
    private final IrrigationRepository repository;

    public IrrigationFlowService(IrrigationRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public IrrigationFlow.Result report(ReportPeriod period) {
        return IrrigationFlow.calculate(repository.findByWateringDateBetweenOrderByWateringDateDescIdDesc(period.from(),period.to()).stream().map(i->new IrrigationFlow.Entry(i.getFieldName(),i.getLitres(),i.getDurationMinutes())).toList());
    }
}
