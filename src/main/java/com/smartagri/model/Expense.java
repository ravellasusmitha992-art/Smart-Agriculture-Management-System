package com.smartagri.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Entity
@Table(indexes = @Index(name="idx_expense_date", columnList="expense_date"))
public class Expense {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String description;
    @Column(name="expense_date", nullable=false) private LocalDate expenseDate;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal amount;
    @Column(nullable=false) private String category;
    public Long getId() { return id; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate value) { expenseDate = value; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal value) { amount = value; }
    public String getCategory() { return category; }
    public void setCategory(String value) { category = value; }
}
