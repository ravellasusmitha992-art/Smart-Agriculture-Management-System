package com.smartagri.repo;
import com.smartagri.model.FarmTask; import org.springframework.data.jpa.repository.JpaRepository;
public interface FarmTaskRepository extends JpaRepository<FarmTask,Long> {}
