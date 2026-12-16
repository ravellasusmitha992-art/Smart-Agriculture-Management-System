package com.smartagri.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaterUsageTest {

    @Test
    void rejectsNullField() {
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading(null, BigDecimal.ONE, 1));
    }

    @Test
    void rejectsBlankField() {
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading("  ", BigDecimal.ONE, 1));
    }

    @Test
    void rejectsNullOrNonPositiveLitres() {
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading("North", null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading("North", BigDecimal.ZERO, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading("North", BigDecimal.valueOf(-2), 1));
    }

    @Test
    void rejectsNonPositiveMinutes() {
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading("North", BigDecimal.ONE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new WaterUsage.Reading("North", BigDecimal.ONE, -5));
    }

    @Test
    void returnsEmptyListForNoReadings() {
        assertTrue(WaterUsage.summarize(List.of()).isEmpty());
    }

    @Test
    void groupsFieldNamesIgnoringCaseAndWhitespace() {
        var result = WaterUsage.summarize(List.of(
                new WaterUsage.Reading(" North ", BigDecimal.valueOf(10), 5),
                new WaterUsage.Reading("north", BigDecimal.valueOf(20), 10),
                new WaterUsage.Reading("NORTH", BigDecimal.valueOf(5), 5)
        ));

        assertEquals(1, result.size());
        assertEquals("North", result.get(0).field());
        assertEquals(3, result.get(0).events());
        assertEquals(new BigDecimal("35"), result.get(0).litres());
        assertEquals(20, result.get(0).minutes());
    }

    @Test
    void calculatesLitresPerMinuteWithHalfUpRounding() {
        var result = WaterUsage.summarize(List.of(
                new WaterUsage.Reading("East", BigDecimal.ONE, 6)
        ));

        assertEquals(new BigDecimal("0.17"), result.get(0).litresPerMinute());
    }

    @Test
    void sortsByLitresDescending() {
        var result = WaterUsage.summarize(List.of(
                new WaterUsage.Reading("Low", BigDecimal.valueOf(5), 5),
                new WaterUsage.Reading("High", BigDecimal.valueOf(30), 10),
                new WaterUsage.Reading("Medium", BigDecimal.valueOf(15), 5)
        ));

        assertEquals(List.of("High", "Medium", "Low"),
                result.stream().map(WaterUsage.FieldTotal::field).toList());
    }

    @Test
    void sortsEqualTotalsByFieldName() {
        var result = WaterUsage.summarize(List.of(
                new WaterUsage.Reading("West", BigDecimal.TEN, 5),
                new WaterUsage.Reading("East", BigDecimal.TEN, 5)
        ));

        assertEquals(List.of("East", "West"),
                result.stream().map(WaterUsage.FieldTotal::field).toList());
    }

    @Test
    void calculatesIndependentTotalsForDifferentFields() {
        var result = WaterUsage.summarize(List.of(
                new WaterUsage.Reading("Field A", BigDecimal.valueOf(12), 4),
                new WaterUsage.Reading("Field B", BigDecimal.valueOf(20), 10)
        ));

        assertEquals(2, result.size());
        assertEquals(new BigDecimal("12"), result.get(1).litres());
        assertEquals(new BigDecimal("20"), result.get(0).litres());
    }
}
