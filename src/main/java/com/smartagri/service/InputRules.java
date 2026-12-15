package com.smartagri.service;

import java.time.LocalDate;
import java.util.Set;

public final class InputRules {
    private InputRules() {}
    public static String required(String value, String field) {
        String result = optional(value, field);
        if (result.isBlank()) throw new IllegalArgumentException(field + " is required");
        return result;
    }
    public static String optional(String value, String field) {
        String result = value == null ? "" : value.strip();
        if (result.length() > 200) throw new IllegalArgumentException(field + " exceeds 200 characters");
        return result;
    }
    public static String choice(String value, String field, String... allowed) {
        if (value == null || !Set.of(allowed).contains(value)) throw new IllegalArgumentException("Invalid " + field);
        return value;
    }
    public static String date(String value, String field) {
        if (value == null || value.isBlank()) return "";
        try { return LocalDate.parse(value).toString(); }
        catch (java.time.format.DateTimeParseException ex) { throw new IllegalArgumentException("Invalid " + field); }
    }
    public static int nonnegative(Integer value, String field) {
        if (value == null || value < 0) throw new IllegalArgumentException(field + " must be nonnegative");
        return value;
    }
    public static String email(String value) {
        String email = optional(value, "Email");
        if (!email.isEmpty() && !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Invalid email");
        return email;
    }
}
