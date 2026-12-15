package com.smartagri.repo;
import com.smartagri.model.InventoryItem; import org.springframework.data.jpa.repository.JpaRepository;
public interface InventoryRepository extends JpaRepository<InventoryItem,Long> {}
