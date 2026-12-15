package com.smartagri.repo;
import com.smartagri.model.EquipmentServiceJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentServiceJobRepository extends JpaRepository<EquipmentServiceJob,Long> {
    List<EquipmentServiceJob> findByEquipmentIdOrderByDueDateAscIdAsc(Long equipmentId);
}
