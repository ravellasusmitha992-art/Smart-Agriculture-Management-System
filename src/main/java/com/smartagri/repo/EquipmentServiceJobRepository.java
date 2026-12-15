package com.smartagri.repo;
import com.smartagri.model.EquipmentServiceJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentServiceJobRepository extends JpaRepository<EquipmentServiceJob,Long> {
    List<EquipmentServiceJob> findByEquipmentIdOrderByDueDateAscIdAsc(Long equipmentId);
    List<EquipmentServiceJob> findByCompletedDateIsNullAndDueDateLessThanEqualOrderByDueDateAscIdAsc(java.time.LocalDate lastDay);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<EquipmentServiceJob> findByIdAndEquipmentId(Long id,Long equipmentId);
}
