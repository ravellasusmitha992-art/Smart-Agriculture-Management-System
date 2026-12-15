package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class IrrigationFlow {
    public record Entry(String field,BigDecimal litres,Integer minutes) {}
    public record Row(String field,BigDecimal litres,long minutes,BigDecimal litresPerMinute,int events) {}
    public record Result(List<Row> fields,int excludedEvents) {}
    private static class Accumulator {BigDecimal litres=BigDecimal.ZERO;long minutes;int events;}
    public static Result calculate(List<Entry> entries){
        Map<String,Accumulator> groups=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);int excluded=0;
        for(var e:entries){if(e.litres()==null||e.litres().signum()<0||e.minutes()==null||e.minutes()<=0){excluded++;continue;}var a=groups.computeIfAbsent(e.field().strip(),k->new Accumulator());a.litres=a.litres.add(e.litres());a.minutes+=e.minutes();a.events++;}
        List<Row> rows=new ArrayList<>();groups.forEach((field,a)->rows.add(new Row(field,a.litres,a.minutes,a.litres.divide(BigDecimal.valueOf(a.minutes),2,RoundingMode.HALF_UP),a.events)));return new Result(List.copyOf(rows),excluded);
    }
}
