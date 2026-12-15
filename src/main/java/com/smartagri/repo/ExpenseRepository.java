package com.smartagri.repo;
import com.smartagri.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByExpenseDateDescIdDesc();
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(LocalDate from, LocalDate to);
}
