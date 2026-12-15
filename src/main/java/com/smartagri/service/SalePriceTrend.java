package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class SalePriceTrend {
    public record Entry(String crop,LocalDate date,BigDecimal quantity,BigDecimal price) {}
    public record Row(String crop,YearMonth month,BigDecimal quantity,BigDecimal weightedPrice,BigDecimal minimum,BigDecimal maximum) {}
    public record Result(List<Row> rows) {}
    private record Key(String crop,YearMonth month) {}
    public static Result calculate(List<Entry> entries) {
        Map<Key,List<Entry>> groups=new HashMap<>();
        for(var e:entries) if(e.quantity().signum()>0) groups.computeIfAbsent(new Key(e.crop().strip().toLowerCase(Locale.ROOT),YearMonth.from(e.date())),k->new ArrayList<>()).add(e);
        List<Row> rows=new ArrayList<>();
        groups.forEach((key,group)->{
            BigDecimal quantity=BigDecimal.ZERO,revenue=BigDecimal.ZERO,min=group.get(0).price(),max=min;
            for(var e:group){quantity=quantity.add(e.quantity());revenue=revenue.add(e.quantity().multiply(e.price()));min=min.min(e.price());max=max.max(e.price());}
            rows.add(new Row(key.crop(),key.month(),quantity,revenue.divide(quantity,2,RoundingMode.HALF_UP),min,max));
        });
        rows.sort(Comparator.comparing(Row::crop).thenComparing(Row::month));return new Result(List.copyOf(rows));
    }
}
