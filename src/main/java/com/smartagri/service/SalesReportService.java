package com.smartagri.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smartagri.model.Expense;
@Service
public class SalesReportService {
    private final FarmSaleService sales;
    private final ExpenseService expenses;
    public SalesReportService(FarmSaleService sales,ExpenseService expenses){this.sales=sales;this.expenses=expenses;}
    @Transactional(readOnly=true) public SalesSummary report(ReportPeriod period){
        var entries=sales.list(period).stream().map(s->new SalesSummary.Entry(s.getCropName(),s.getRevenue())).toList();
        var costs=expenses.between(period.from(),period.to()).stream().map(Expense::getAmount).toList();
        return SalesSummary.calculate(entries,costs);
    }
}
