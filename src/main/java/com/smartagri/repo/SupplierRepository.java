package com.smartagri.repo;
import com.smartagri.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier,Long> {
    boolean existsByCode(String code);
    List<Supplier> findAllByOrderByCodeAsc();
    List<Supplier> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderByCodeAsc(String name,String code);
}
