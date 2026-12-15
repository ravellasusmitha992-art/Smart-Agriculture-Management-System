package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class BuyerConcentration {
    public record Entry(String buyer, BigDecimal revenue) {}
    public record Buyer(String name, BigDecimal revenue, BigDecimal sharePercent) {}
    public record Result(BigDecimal totalRevenue, List<Buyer> buyers, BigDecimal concentrationIndex) {}
    public static Result calculate(List<Entry> entries) {
        Map<String,BigDecimal> totals = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Entry e: entries) totals.merge(e.buyer().strip(),e.revenue(),BigDecimal::add);
        BigDecimal total=totals.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        List<Buyer> buyers=new ArrayList<>(); BigDecimal index=BigDecimal.ZERO;
        for (var e:totals.entrySet()) {
            BigDecimal share=total.signum()==0?BigDecimal.ZERO:e.getValue().multiply(BigDecimal.valueOf(100)).divide(total,8,RoundingMode.HALF_UP);
            index=index.add(share.multiply(share)); buyers.add(new Buyer(e.getKey(),e.getValue(),share.setScale(2,RoundingMode.HALF_UP)));
        }
        buyers.sort(Comparator.comparing(Buyer::revenue).reversed().thenComparing(Buyer::name));
        return new Result(total,List.copyOf(buyers),index.setScale(2,RoundingMode.HALF_UP));
    }
}
