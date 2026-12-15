package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class HarvestLoss {
    public record Entry(String field,BigDecimal totalKg,BigDecimal rejectedKg) {}
    public record Row(String field,BigDecimal totalKg,BigDecimal rejectedKg,BigDecimal rejectionPercent) {}
    public record Result(List<Row> fields,BigDecimal rejectedKg,int invalidRecords) {}
    public static Result calculate(List<Entry> entries) {
        Map<String,BigDecimal[]> sums=new TreeMap<>(String.CASE_INSENSITIVE_ORDER); int invalid=0;
        for(var e:entries){if(e.totalKg().signum()<0||e.rejectedKg().signum()<0||e.rejectedKg().compareTo(e.totalKg())>0){invalid++;continue;}var a=sums.computeIfAbsent(e.field().strip(),k->new BigDecimal[]{BigDecimal.ZERO,BigDecimal.ZERO});a[0]=a[0].add(e.totalKg());a[1]=a[1].add(e.rejectedKg());}
        List<Row> rows=new ArrayList<>();BigDecimal rejected=BigDecimal.ZERO;
        for(var e:sums.entrySet()){var a=e.getValue();rejected=rejected.add(a[1]);rows.add(new Row(e.getKey(),a[0],a[1],a[0].signum()==0?null:a[1].multiply(BigDecimal.valueOf(100)).divide(a[0],2,RoundingMode.HALF_UP)));}
        rows.sort(Comparator.comparing(Row::rejectedKg).reversed().thenComparing(Row::field));return new Result(List.copyOf(rows),rejected,invalid);
    }
}
