package com.smartagri.repo;
import com.smartagri.model.Crop; import org.springframework.data.jpa.repository.JpaRepository;
public interface CropRepository extends JpaRepository<Crop,Long> {}
