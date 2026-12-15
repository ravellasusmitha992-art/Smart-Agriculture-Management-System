package com.smartagri.service;
import com.smartagri.model.InventoryItem;
import com.smartagri.repo.InventoryRepository;
import com.smartagri.repo.InventoryWriteLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class InventoryService {
    private final InventoryRepository repository;
    private final InventoryWriteLock lock;
    public InventoryService(InventoryRepository repository, InventoryWriteLock lock) {
        this.repository = repository;
        this.lock = lock;
    }
    public List<InventoryItem> list() { return repository.findAll(); }
    public InventoryItem get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public InventoryItem save(Long id, String itemName, String category, Integer quantity, String unit, Integer reorderLevel) {
        String name = InputRules.required(itemName, "itemName");
        String group = InputRules.choice(category, "category", "Seeds", "Fertilizer", "Pesticide", "Equipment", "Other");
        int stock = InputRules.nonnegative(quantity, "quantity");
        String measure = InputRules.required(unit, "unit");
        int threshold = InputRules.nonnegative(reorderLevel, "reorderLevel");
        InventoryItem record = id == null ? new InventoryItem() : lock.lockById(id).orElseThrow();
        record.setItemName(name);
        record.setCategory(group);
        record.setQuantity(stock);
        record.setUnit(measure);
        record.setReorderLevel(threshold);
        return repository.save(record);
    }
    @Transactional
    public void delete(Long id) { repository.delete(lock.lockById(id).orElseThrow()); }
}
