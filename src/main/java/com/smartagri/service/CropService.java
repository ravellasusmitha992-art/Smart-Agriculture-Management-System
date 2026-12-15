package com.smartagri.service;
import com.smartagri.model.Crop;
import com.smartagri.repo.CropRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class CropService {
    private final CropRepository repository;
    public CropService(CropRepository repository) { this.repository = repository; }
    public List<Crop> list() { return repository.findAll(); }
    public Crop get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public Crop save(Long id, String name, String season, String sowingDate, String status, String farmerName) {
        Crop record = id == null ? new Crop() : get(id);
        record.setName(InputRules.required(name, "name"));
        record.setSeason(InputRules.choice(season, "season", "Kharif", "Rabi", "Summer"));
        record.setSowingDate(InputRules.date(sowingDate, "sowingDate"));
        record.setStatus(InputRules.choice(status, "status", "Planned", "Growing", "Harvested"));
        record.setFarmerName(InputRules.required(farmerName, "farmerName"));
        return repository.save(record);
    }
    @Transactional
    public void delete(Long id) { repository.delete(get(id)); }
}
