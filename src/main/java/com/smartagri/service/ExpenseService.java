package com.smartagri.service;
import com.smartagri.model.Expense;
import com.smartagri.repo.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
@Service
public class ExpenseService {
    private final ExpenseRepository repository;
    public ExpenseService(ExpenseRepository repository) { this.repository = repository; }
    public List<Expense> list() { return repository.findAllByOrderByExpenseDateDescIdDesc(); }
    public List<Expense> between(LocalDate from, LocalDate to) {
        return repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(from, to);
    }
    public Expense get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public Expense save(Long id, String description, LocalDate expenseDate, BigDecimal amount, String category) {
        Expense record = id == null ? new Expense() : get(id);
        record.setDescription(InputRules.required(description, "Description"));
        if (expenseDate == null || expenseDate.isAfter(LocalDate.now())) throw new IllegalArgumentException("Expense date cannot be in the future");
        record.setExpenseDate(expenseDate);
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2 || amount.compareTo(new BigDecimal("999999999999.99")) > 0) throw new IllegalArgumentException("Invalid Amount (INR)");
        record.setAmount(amount);
        record.setCategory(InputRules.required(category, "Category"));
        return repository.save(record);
    }
    @Transactional public void delete(Long id) { repository.delete(get(id)); }
    public BigDecimal total(List<Expense> records) {
        return records.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
