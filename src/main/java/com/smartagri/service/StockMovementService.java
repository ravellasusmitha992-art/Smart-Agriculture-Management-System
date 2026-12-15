package com.smartagri.service;
import com.smartagri.model.StockMovement;
import com.smartagri.repo.InventoryWriteLock;
import com.smartagri.repo.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.time.Instant;

@Service
public class StockMovementService {
    private final InventoryWriteLock inventory;
    private final StockMovementRepository movements;
    public StockMovementService(InventoryWriteLock inventory,StockMovementRepository movements){
        this.inventory=inventory;this.movements=movements;
    }
    @Transactional
    public StockMovement record(Long itemId,int delta,String reason){
        String explanation=InputRules.required(reason,"Movement reason");
        var item=inventory.lockById(itemId).orElseThrow();
        int after=StockQuantity.adjust(item.getQuantity(),delta);
        var movement=new StockMovement(itemId,item.getItemName(),item.getUnit(),delta,item.getQuantity(),after,explanation,Instant.now());
        item.setQuantity(after);
        return movements.save(movement);
    }
    @Transactional(readOnly=true)
    public Page<StockMovement> history(Long itemId,int page){
        if(page<0 || page>100000) throw new IllegalArgumentException("Invalid page number");
        return movements.findByItemIdOrderByRecordedAtDescIdDesc(itemId,PageRequest.of(page,25));
    }
}
