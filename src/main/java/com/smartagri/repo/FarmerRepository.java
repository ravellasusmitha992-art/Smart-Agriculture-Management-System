package com.smartagri.repo;
import com.smartagri.model.Farmer; import org.springframework.data.jpa.repository.JpaRepository;
public interface FarmerRepository extends JpaRepository<Farmer,Long> {}
