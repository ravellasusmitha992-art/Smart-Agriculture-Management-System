package com.smartagri.service;
import com.smartagri.model.Harvest;
import com.smartagri.repo.HarvestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

@Service
public class HarvestService {
    private static final BigDecimal LIMIT = new BigDecimal("999999999999.99");
    private final HarvestRepository repository;
    public HarvestService(HarvestRepository repository) { this.repository = repository; }
    public record Register(List<Harvest> batches, BigDecimal totalKg, BigDecimal marketableKg) {}

    @Transactional
    public Harvest record(String crop, String field, LocalDate date, BigDecimal total, BigDecimal rejected) {
        return save(null,crop,field,date,total,rejected);
    }
    @Transactional
    public Harvest save(Long id,String crop,String field,LocalDate date,BigDecimal total,BigDecimal rejected) {
        if (date == null || date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid harvest date");
        if (!validWeight(total) || total.signum() == 0 || !validWeight(rejected) || rejected.compareTo(total) > 0) {
            throw new IllegalArgumentException("Rejected weight must be between zero and total weight");
        }
        String cropName=InputRules.required(crop,"Crop");
        String fieldName=InputRules.required(field,"Field");
        if (id == null) return repository.save(new Harvest(cropName,fieldName,date,total,rejected));
        var existing=get(id);
        existing.revise(cropName,fieldName,date,total,rejected);
        return repository.save(existing);
    }
    @Transactional(readOnly=true)
    public Harvest get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public LocalDate delete(Long id) {
        var batch=get(id);
        var date=batch.getHarvestDate();
        repository.delete(batch);
        return date;
    }
    private boolean validWeight(BigDecimal value) {
        return value != null && value.signum() >= 0 && value.scale() <= 2 && value.compareTo(LIMIT) <= 0;
    }
    @Transactional(readOnly=true)
    public Register register(ReportPeriod period) {
        var rows = repository.findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(period.from(), period.to());
        return new Register(rows, rows.stream().map(Harvest::getTotalKg).reduce(BigDecimal.ZERO, BigDecimal::add),
            rows.stream().map(Harvest::getMarketableKg).reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
