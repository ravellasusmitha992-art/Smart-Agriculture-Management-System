package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class ExpenseDrivers {
    public record Entry(String category,LocalDate date,BigDecimal amount) {}
    public record Row(String category,BigDecimal firstHalf,BigDecimal secondHalf,BigDecimal change,BigDecimal changePercent) {}
    public record Result(LocalDate splitDate,List<Row> categories) {}
    public static Result calculate(ReportPeriod period,List<Entry> entries){
        long days=java.time.temporal.ChronoUnit.DAYS.between(period.from(),period.to())+1;
        LocalDate split=period.from().plusDays((days+1)/2-1);Map<String,BigDecimal[]> totals=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(var e:entries)if(period.contains(e.date())){var a=totals.computeIfAbsent(e.category().strip(),k->new BigDecimal[]{BigDecimal.ZERO,BigDecimal.ZERO});int i=e.date().isAfter(split)?1:0;a[i]=a[i].add(e.amount());}
        List<Row> rows=new ArrayList<>();totals.forEach((category,a)->{BigDecimal change=a[1].subtract(a[0]);rows.add(new Row(category,a[0],a[1],change,a[0].signum()==0?null:change.multiply(BigDecimal.valueOf(100)).divide(a[0],2,RoundingMode.HALF_UP)));});rows.sort(Comparator.comparing(Row::change).reversed().thenComparing(Row::category));return new Result(split,List.copyOf(rows));
    }
}
