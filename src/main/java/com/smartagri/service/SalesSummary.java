package com.smartagri.service;
import java.math.BigDecimal;
import java.util.*;
public record SalesSummary(BigDecimal revenue,BigDecimal expenditure,BigDecimal operatingSurplus,Map<String,BigDecimal> revenueByCrop) {
    public record Entry(String crop,BigDecimal revenue) {}
    public static SalesSummary calculate(List<Entry> sales,List<BigDecimal> expenses){
        Map<String,BigDecimal> grouped=new TreeMap<>();
        for(var sale:sales) grouped.merge(sale.crop(),sale.revenue(),BigDecimal::add);
        BigDecimal revenue=grouped.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal spent=expenses.stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        return new SalesSummary(revenue,spent,revenue.subtract(spent),Collections.unmodifiableMap(grouped));
    }
}
