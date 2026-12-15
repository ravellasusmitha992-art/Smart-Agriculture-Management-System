package com.smartagri.repo;
import com.smartagri.model.FieldActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface FieldActivityRepository extends JpaRepository<FieldActivity,Long> {
    List<FieldActivity> findByFieldIdAndActivityDateBetweenOrderByActivityDateDescIdDesc(Long fieldId,LocalDate from,LocalDate to);
}
