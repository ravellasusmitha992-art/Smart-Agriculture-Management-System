package com.smartagri.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
@Service
public class BudgetReportService {
    private final ExpenseService expenses;
    public BudgetReportService(ExpenseService expenses) { this.expenses=expenses; }
    public record Report(ReportPeriod period, BudgetAnalysis.Result analysis) {}
    @Transactional(readOnly=true)
    public Report report(ReportPeriod period,BigDecimal budget) {
        var costs=expenses.between(period.from(),period.to()).stream().map(row->new BudgetAnalysis.Cost(row.getCategory(),row.getAmount())).toList();
        return new Report(period,BudgetAnalysis.analyze(budget,costs));
    }
}
