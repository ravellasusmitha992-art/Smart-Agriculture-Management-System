package com.smartagri.repo;
import com.smartagri.model.SoilObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface SoilObservationRepository extends JpaRepository<SoilObservation,Long>{
    List<SoilObservation> findBySampleDateBetweenOrderBySampleDateDescIdDesc(LocalDate from,LocalDate to);
}
