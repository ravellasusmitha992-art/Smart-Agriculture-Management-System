package com.smartagri.service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
public final class BudgetAnalysis {
    private BudgetAnalysis() {}
    public record Cost(String category, BigDecimal amount) {
        public Cost {
            if (category==null || category.isBlank() || amount==null || amount.signum()<0) throw new IllegalArgumentException("Invalid cost");
        }
    }
    public record Category(String name, BigDecimal spent) {}
    public record Result(BigDecimal budget, BigDecimal spent, BigDecimal remaining, BigDecimal utilizationPercent, List<Category> categories) {}
    public static Result analyze(BigDecimal budget,List<Cost> costs) {
        if (budget==null || budget.signum()<=0 || budget.scale()>2 || budget.compareTo(new BigDecimal("999999999999.99"))>0) {
            throw new IllegalArgumentException("Budget must be positive and have at most two decimal places");
        }
        Map<String,BigDecimal> totals=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(Cost cost:costs) totals.merge(cost.category().strip(),cost.amount(),BigDecimal::add);
        BigDecimal spent=totals.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        var categories=totals.entrySet().stream().map(entry->new Category(entry.getKey(),entry.getValue()))
            .sorted(Comparator.comparing(Category::spent).reversed().thenComparing(Category::name)).toList();
        return new Result(budget,spent,budget.subtract(spent),spent.multiply(BigDecimal.valueOf(100)).divide(budget,2,RoundingMode.HALF_UP),categories);
    }
}
