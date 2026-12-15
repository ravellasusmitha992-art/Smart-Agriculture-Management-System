package com.smartagri.service;
import com.smartagri.repo.FarmSaleRepository;
import com.smartagri.repo.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class MonthlyCashService {
    private final FarmSaleRepository repository;
    private final ExpenseRepository expenses;
    public MonthlyCashService(FarmSaleRepository repository, ExpenseRepository expenses) { this.repository=repository; this.expenses=expenses; }
    @Transactional(readOnly=true)
    public MonthlyCash.Result report(ReportPeriod period) {
        var entries=new java.util.ArrayList<MonthlyCash.Entry>();
        repository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(period.from(),period.to()).forEach(s->entries.add(new MonthlyCash.Entry(s.getSaleDate(),s.getRevenue(),true)));
        expenses.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(period.from(),period.to()).forEach(e->entries.add(new MonthlyCash.Entry(e.getExpenseDate(),e.getAmount(),false)));
        return MonthlyCash.calculate(period,entries);
    }
}
