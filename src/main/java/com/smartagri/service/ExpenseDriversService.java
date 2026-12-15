package com.smartagri.service;
import com.smartagri.repo.ExpenseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ExpenseDriversService {
    private final ExpenseRepository repository;

    public ExpenseDriversService(ExpenseRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public ExpenseDrivers.Result report(ReportPeriod period) {
        return ExpenseDrivers.calculate(period,repository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(period.from(),period.to()).stream().map(e->new ExpenseDrivers.Entry(e.getCategory(),e.getExpenseDate(),e.getAmount())).toList());
    }
}
