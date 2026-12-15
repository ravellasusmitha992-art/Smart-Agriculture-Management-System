package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class InventoryExposure {
    public record Entry(String name,String unit,Integer quantity,Integer reorderLevel) {}
    public record Shortage(String item,String unit,int quantity,int reorderLevel,long deficit) {}
    public record UnitTotal(String unit,long deficit,int items) {}
    public record Result(List<Shortage> shortages,List<UnitTotal> units,int invalidRecords) {}
    public static Result calculate(List<Entry> entries){
        List<Shortage> rows=new ArrayList<>();Map<String,long[]> totals=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);int invalid=0;
        for(var e:entries){if(e.quantity()==null||e.reorderLevel()==null||e.quantity()<0||e.reorderLevel()<0||e.unit()==null||e.unit().isBlank()){invalid++;continue;}long gap=(long)e.reorderLevel()-e.quantity();if(gap<=0)continue;String unit=e.unit().strip();rows.add(new Shortage(e.name(),unit,e.quantity(),e.reorderLevel(),gap));var a=totals.computeIfAbsent(unit,k->new long[2]);a[0]+=gap;a[1]++;}
        rows.sort(Comparator.comparing(Shortage::unit,String.CASE_INSENSITIVE_ORDER).thenComparing(Shortage::deficit,Comparator.reverseOrder()).thenComparing(Shortage::item,Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        List<UnitTotal> units=new ArrayList<>();totals.forEach((unit,a)->units.add(new UnitTotal(unit,a[0],Math.toIntExact(a[1]))));return new Result(List.copyOf(rows),List.copyOf(units),invalid);
    }
}
