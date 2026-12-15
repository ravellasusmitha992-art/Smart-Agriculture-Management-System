package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class SoilChange {
    public record Entry(String field,LocalDate date,Long id,BigDecimal ph,BigDecimal organicMatter) {}
    public record Row(String field,int samples,LocalDate firstDate,LocalDate lastDate,BigDecimal phChange,BigDecimal organicMatterChange) {}
    public record Result(List<Row> fields) {}
    public static Result calculate(List<Entry> entries){
        Map<String,List<Entry>> groups=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(var e:entries)groups.computeIfAbsent(e.field().strip(),k->new ArrayList<>()).add(e);
        List<Row> rows=new ArrayList<>();
        groups.forEach((field,group)->{group.sort(Comparator.comparing(Entry::date).thenComparing(Entry::id,Comparator.nullsFirst(Comparator.naturalOrder())));var first=group.get(0);var last=group.get(group.size()-1);boolean comparable=first.date().isBefore(last.date());rows.add(new Row(field,group.size(),first.date(),last.date(),comparable?difference(first.ph(),last.ph()):null,comparable?difference(first.organicMatter(),last.organicMatter()):null));});
        return new Result(List.copyOf(rows));
    }
    private static BigDecimal difference(BigDecimal a,BigDecimal b){return a==null||b==null?null:b.subtract(a);}
}
