package com.smartagri.repo;
import com.smartagri.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
public interface StockMovementRepository extends JpaRepository<StockMovement,Long> {
    Page<StockMovement> findByItemIdOrderByRecordedAtDescIdDesc(Long itemId,Pageable page);
}
