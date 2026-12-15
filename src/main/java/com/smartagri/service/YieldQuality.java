package com.smartagri.service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public final class YieldQuality {
    private YieldQuality() {}
    public record Sample(String crop,BigDecimal total,BigDecimal rejected) {}
    public record Row(String crop,int batches,BigDecimal totalKg,BigDecimal rejectedKg,BigDecimal marketableKg,BigDecimal rejectedPercent) {}
    private record Totals(int batches,BigDecimal total,BigDecimal rejected) {
        Totals add(Sample sample){return new Totals(batches+1,total.add(sample.total()),rejected.add(sample.rejected()));}
    }
    public static BigDecimal percentage(BigDecimal rejected,BigDecimal total){
        if(total.signum()==0) return BigDecimal.ZERO.setScale(2);
        return rejected.multiply(BigDecimal.valueOf(100)).divide(total,2,RoundingMode.HALF_UP);
    }
    public static List<Row> summarize(List<Sample> samples){
        Map<String,Totals> grouped=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(var sample:samples){
            if(sample.total().signum()<0 || sample.rejected().signum()<0 || sample.rejected().compareTo(sample.total())>0)
                throw new IllegalArgumentException("Invalid harvest weights");
            grouped.compute(sample.crop().strip(),(name,old)->(old==null?new Totals(0,BigDecimal.ZERO,BigDecimal.ZERO):old).add(sample));
        }
        return grouped.entrySet().stream().map(entry->{
            var value=entry.getValue();
            return new Row(entry.getKey(),value.batches(),value.total(),value.rejected(),value.total().subtract(value.rejected()),percentage(value.rejected(),value.total()));
        }).toList();
    }
}
