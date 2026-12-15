package com.smartagri.repo;
import com.smartagri.model.FarmEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FarmEquipmentRepository extends JpaRepository<FarmEquipment,Long> {
    boolean existsByAssetCode(String code);
    List<FarmEquipment> findAllByOrderByAssetCodeAsc();
    List<FarmEquipment> findByStatusOrderByAssetCodeAsc(FarmEquipment.Status status);
}
