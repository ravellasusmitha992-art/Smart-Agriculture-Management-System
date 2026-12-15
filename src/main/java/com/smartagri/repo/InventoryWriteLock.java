package com.smartagri.repo;
import com.smartagri.model.InventoryItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public class InventoryWriteLock {
    private final EntityManager entityManager;
    public InventoryWriteLock(EntityManager entityManager){this.entityManager=entityManager;}
    public Optional<InventoryItem> lockById(Long id){
        return Optional.ofNullable(entityManager.find(InventoryItem.class,id,LockModeType.PESSIMISTIC_WRITE));
    }
}
