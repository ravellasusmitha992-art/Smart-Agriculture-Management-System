package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SoilChangeTest {
 @Test void comparesChronologicalSamplesAndPreservesMissingValues(){var d=LocalDate.of(2025,1,1);var r=SoilChange.calculate(List.of(new SoilChange.Entry("A",d.plusDays(3),2L,new BigDecimal("6.5"),null),new SoilChange.Entry("a",d,1L,new BigDecimal("6.0"),BigDecimal.ONE)));assertEquals(new BigDecimal("0.5"),r.fields().get(0).phChange());assertNull(r.fields().get(0).organicMatterChange());}
 @Test void singleSampleDoesNotImplyChange(){assertNull(SoilChange.calculate(List.of(new SoilChange.Entry("A",LocalDate.now(),1L,BigDecimal.TEN,null))).fields().get(0).phChange());}
}
