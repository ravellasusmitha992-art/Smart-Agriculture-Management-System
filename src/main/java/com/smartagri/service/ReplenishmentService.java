package com.smartagri.service;
import com.smartagri.repo.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;

@Service
public class ReplenishmentService {
    private final InventoryRepository repository;
    public ReplenishmentService(InventoryRepository repository) { this.repository=repository; }
    public record Line(Long id, String name, String unit, int onHand, long suggestedOrder) {}
    @Transactional(readOnly=true)
    public List<Line> plan(int buffer) {
        ReorderPolicy.recommend(0,0,buffer);
        return repository.findAll().stream()
            .filter(row -> row.getQuantity()!=null && row.getReorderLevel()!=null && row.getQuantity()>=0 && row.getReorderLevel()>=0)
            .map(row -> new Line(row.getId(),row.getItemName(),row.getUnit(),row.getQuantity(),
                ReorderPolicy.recommend(row.getQuantity(),row.getReorderLevel(),buffer).orderQuantity()))
            .filter(line -> line.suggestedOrder()>0)
            .sorted(Comparator.comparingLong(Line::suggestedOrder).reversed().thenComparing(Line::id))
            .toList();
    }
}
