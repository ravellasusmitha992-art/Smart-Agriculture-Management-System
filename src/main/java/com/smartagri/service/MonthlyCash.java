package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class MonthlyCash {
    public record Entry(LocalDate date,BigDecimal amount,boolean income) {}
    public record Month(YearMonth month,BigDecimal revenue,BigDecimal expenses,BigDecimal net) {}
    public record Result(List<Month> months,BigDecimal netTotal) {}
    public static Result calculate(ReportPeriod period,List<Entry> entries) {
        Map<YearMonth,BigDecimal> income=new HashMap<>(),cost=new HashMap<>();
        for(var e:entries) if(period.contains(e.date())) (e.income()?income:cost).merge(YearMonth.from(e.date()),e.amount(),BigDecimal::add);
        List<Month> rows=new ArrayList<>(); BigDecimal total=BigDecimal.ZERO;
        for(YearMonth month=YearMonth.from(period.from());!month.isAfter(YearMonth.from(period.to()));month=month.plusMonths(1)) {
            BigDecimal a=income.getOrDefault(month,BigDecimal.ZERO),b=cost.getOrDefault(month,BigDecimal.ZERO),net=a.subtract(b);
            rows.add(new Month(month,a,b,net));total=total.add(net);
        }
        return new Result(List.copyOf(rows),total);
    }
}
