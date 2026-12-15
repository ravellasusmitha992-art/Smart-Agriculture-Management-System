package com.smartagri.repo;
import com.smartagri.model.Irrigation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;
public interface IrrigationRepository extends JpaRepository<Irrigation, Long> {
    List<Irrigation> findAllByOrderByWateringDateDescIdDesc();
    List<Irrigation> findByWateringDateBetweenOrderByWateringDateDescIdDesc(LocalDate from, LocalDate to);
}
