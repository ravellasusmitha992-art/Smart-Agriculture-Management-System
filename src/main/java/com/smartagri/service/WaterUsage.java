package com.smartagri.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public final class WaterUsage {
    private WaterUsage() {}
    public record Reading(String field, BigDecimal litres, int minutes) {
        public Reading {
            if (field == null || field.isBlank() || litres == null || litres.signum() <= 0 || minutes <= 0) {
                throw new IllegalArgumentException("Invalid water usage reading");
            }
        }
    }
    public record FieldTotal(String field, long events, BigDecimal litres, long minutes, BigDecimal litresPerMinute) {}
    private static final class Accumulator {
        long events;
        BigDecimal litres = BigDecimal.ZERO;
        long minutes;
        void add(Reading reading) {
            events++;
            litres = litres.add(reading.litres());
            minutes = Math.addExact(minutes, reading.minutes());
        }
        FieldTotal total(String name) {
            return new FieldTotal(name,events,litres,minutes,litres.divide(BigDecimal.valueOf(minutes),2,RoundingMode.HALF_UP));
        }
    }
    public static List<FieldTotal> summarize(List<Reading> readings) {
        Map<String,Accumulator> fields = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Reading reading : readings) {
            fields.computeIfAbsent(reading.field().strip(), key -> new Accumulator()).add(reading);
        }
        return fields.entrySet().stream().map(entry -> entry.getValue().total(entry.getKey()))
            .sorted(Comparator.comparing(FieldTotal::litres).reversed().thenComparing(FieldTotal::field)).toList();
    }
}
