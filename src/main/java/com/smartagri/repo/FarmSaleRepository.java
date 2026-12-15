package com.smartagri.repo;
import com.smartagri.model.FarmSale;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface FarmSaleRepository extends JpaRepository<FarmSale,Long> {
    List<FarmSale> findBySaleDateBetweenOrderBySaleDateDescIdDesc(LocalDate from,LocalDate to);
}
