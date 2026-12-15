package com.smartagri.service;
import com.smartagri.repo.SoilObservationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class SoilChangeService {
    private final SoilObservationRepository repository;

    public SoilChangeService(SoilObservationRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public SoilChange.Result report(ReportPeriod period) {
        return SoilChange.calculate(repository.findBySampleDateBetweenOrderBySampleDateDescIdDesc(period.from(),period.to()).stream().map(o->new SoilChange.Entry(o.getFieldName(),o.getSampleDate(),o.getId(),o.getPh(),o.getOrganicMatterPercent())).toList());
    }
}
