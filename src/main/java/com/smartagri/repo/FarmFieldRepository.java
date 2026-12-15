package com.smartagri.repo;
import com.smartagri.model.FarmField;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FarmFieldRepository extends JpaRepository<FarmField,Long> {
    boolean existsByCode(String code);
    List<FarmField> findAllByOrderByCodeAsc();
    List<FarmField> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderByCodeAsc(String name,String code);
}
