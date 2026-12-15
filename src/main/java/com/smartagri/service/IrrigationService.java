package com.smartagri.service;
import com.smartagri.model.Irrigation;
import com.smartagri.repo.IrrigationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
@Service
public class IrrigationService {
    private final IrrigationRepository repository;
    public IrrigationService(IrrigationRepository repository) { this.repository = repository; }
    public List<Irrigation> list() { return repository.findAllByOrderByWateringDateDescIdDesc(); }
    public List<Irrigation> between(LocalDate from, LocalDate to) {
        return repository.findByWateringDateBetweenOrderByWateringDateDescIdDesc(from, to);
    }
    public Irrigation get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public Irrigation save(Long id, String fieldName, LocalDate wateringDate, BigDecimal litres, Integer durationMinutes) {
        Irrigation record = id == null ? new Irrigation() : get(id);
        record.setFieldName(InputRules.required(fieldName, "Field name"));
        if (wateringDate == null || wateringDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Watering date cannot be in the future");
        record.setWateringDate(wateringDate);
        if (litres == null || litres.signum() <= 0 || litres.scale() > 2 || litres.compareTo(new BigDecimal("999999999999.99")) > 0) throw new IllegalArgumentException("Invalid Water used (litres)");
        record.setLitres(litres);
        if (durationMinutes == null || durationMinutes < 1 || durationMinutes > 1440) throw new IllegalArgumentException("Invalid duration");
        record.setDurationMinutes(durationMinutes);
        return repository.save(record);
    }
    @Transactional public void delete(Long id) { repository.delete(get(id)); }
    public BigDecimal total(List<Irrigation> records) {
        return records.stream().map(Irrigation::getLitres).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
