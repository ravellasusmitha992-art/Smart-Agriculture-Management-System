package com.smartagri.service;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class SoilReadingTest {
    @Test void trimsNamesAndAcceptsMissingOrganicMatter(){var reading=new SoilReading(" North ",LocalDate.now(),new BigDecimal("7.20"),null,null);assertEquals("North",reading.field());assertEquals("",reading.notes());assertNull(reading.organicMatter());}
    @Test void rejectsInvalidRanges(){assertThrows(IllegalArgumentException.class,()->new SoilReading("North",LocalDate.now(),new BigDecimal("14.01"),null,""));assertThrows(IllegalArgumentException.class,()->new SoilReading("North",LocalDate.now(),BigDecimal.ONE,new BigDecimal("100.01"),""));}
    @Test void rejectsFutureDatesAndExtraPrecision(){assertThrows(IllegalArgumentException.class,()->new SoilReading("North",LocalDate.now().plusDays(1),BigDecimal.ONE,null,""));assertThrows(IllegalArgumentException.class,()->new SoilReading("North",LocalDate.now(),new BigDecimal("7.123"),null,""));}
}
