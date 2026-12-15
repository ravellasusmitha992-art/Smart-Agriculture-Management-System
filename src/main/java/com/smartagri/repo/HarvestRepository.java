package com.smartagri.repo;
import com.smartagri.model.Harvest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface HarvestRepository extends JpaRepository<Harvest, Long> {
    List<Harvest> findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(LocalDate from, LocalDate to);
}
