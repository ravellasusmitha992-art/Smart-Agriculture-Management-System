package com.smartagri.repo;
import com.smartagri.model.Irrigation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IrrigationRepository extends JpaRepository<Irrigation, Long> {
    List<Irrigation> findAllByOrderByWateringDateDescIdDesc();
}
