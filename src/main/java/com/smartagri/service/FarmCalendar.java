package com.smartagri.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class FarmCalendar {
    private FarmCalendar() {}
    public record Event(Long id, String kind, String title, String owner, String status, LocalDate date) {}
    public static Optional<LocalDate> parseDate(String value) {
        if (value == null || value.isBlank()) return Optional.empty();
        try { return Optional.of(LocalDate.parse(value)); }
        catch (DateTimeParseException ex) { return Optional.empty(); }
    }
    public static List<Event> inPeriod(ReportPeriod period, List<Event> events, boolean includeCompleted) {
        return events.stream().filter(event -> period.contains(event.date()))
            .filter(event -> includeCompleted || !("Completed".equals(event.status()) || "Harvested".equals(event.status())))
            .sorted(Comparator.comparing(Event::date).thenComparing(Event::kind).thenComparing(Event::title,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)).thenComparing(Event::id,Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }
}
