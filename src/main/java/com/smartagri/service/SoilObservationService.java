package com.smartagri.service;
import com.smartagri.model.SoilObservation;
import com.smartagri.repo.SoilObservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class SoilObservationService {
    private final SoilObservationRepository repository;
    public SoilObservationService(SoilObservationRepository repository){this.repository=repository;}
    @Transactional
    public SoilObservation record(SoilReading reading){
        return repository.save(new SoilObservation(reading.field(),reading.date(),reading.ph(),reading.organicMatter(),reading.notes()));
    }
    @Transactional(readOnly=true)
    public List<SoilObservation> list(ReportPeriod period){return repository.findBySampleDateBetweenOrderBySampleDateDescIdDesc(period.from(),period.to());}
    @Transactional
    public void delete(Long id){repository.delete(repository.findById(id).orElseThrow());}
}
