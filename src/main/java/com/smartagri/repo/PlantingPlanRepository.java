package com.smartagri.repo;
import com.smartagri.model.PlantingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface PlantingPlanRepository extends JpaRepository<PlantingPlan,Long> {
    List<PlantingPlan> findByFieldIdOrderByPlannedDateDescIdDesc(Long fieldId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PlantingPlan> findByIdAndFieldId(Long id,Long fieldId);
}
