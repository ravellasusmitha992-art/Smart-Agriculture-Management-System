package com.smartagri.service;
import com.smartagri.model.Farmer;
import com.smartagri.repo.FarmerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class FarmerService {
    private final FarmerRepository repository;
    public FarmerService(FarmerRepository repository) { this.repository = repository; }
    public List<Farmer> list() { return repository.findAll(); }
    public Farmer get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public Farmer save(Long id, String name, String phone, String village, String landSize, String email) {
        Farmer record = id == null ? new Farmer() : get(id);
        record.setName(InputRules.required(name, "name"));
        record.setPhone(InputRules.optional(phone, "phone"));
        record.setVillage(InputRules.optional(village, "village"));
        record.setLandSize(InputRules.optional(landSize, "landSize"));
        record.setEmail(InputRules.email(email));
        return repository.save(record);
    }
    @Transactional
    public void delete(Long id) { repository.delete(get(id)); }
}
