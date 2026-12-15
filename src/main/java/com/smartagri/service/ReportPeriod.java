package com.smartagri.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ReportPeriod(LocalDate from, LocalDate to) {
    public ReportPeriod {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Start date must be on or before end date");
        }
        if (ChronoUnit.DAYS.between(from, to) > 366) {
            throw new IllegalArgumentException("Choose a reporting period of at most 367 days");
        }
    }
    public boolean contains(LocalDate day) {
        return day != null && !day.isBefore(from) && !day.isAfter(to);
    }
}
