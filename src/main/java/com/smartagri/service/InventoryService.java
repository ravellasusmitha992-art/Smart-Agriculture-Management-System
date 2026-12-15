package com.smartagri.service;
import com.smartagri.model.InventoryItem;
import com.smartagri.repo.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class InventoryService {
    private final InventoryRepository repository;
    public InventoryService(InventoryRepository repository) { this.repository = repository; }
    public List<InventoryItem> list() { return repository.findAll(); }
    public InventoryItem get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public InventoryItem save(Long id, String itemName, String category, Integer quantity, String unit, Integer reorderLevel) {
        InventoryItem record = id == null ? new InventoryItem() : get(id);
        record.setItemName(InputRules.required(itemName, "itemName"));
        record.setCategory(InputRules.choice(category, "category", "Seeds", "Fertilizer", "Pesticide", "Equipment", "Other"));
        record.setQuantity(InputRules.nonnegative(quantity, "quantity"));
        record.setUnit(InputRules.required(unit, "unit"));
        record.setReorderLevel(InputRules.nonnegative(reorderLevel, "reorderLevel"));
        return repository.save(record);
    }
    @Transactional
    public void delete(Long id) { repository.delete(get(id)); }
}
