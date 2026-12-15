package com.smartagri.service;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class WaterUsageTest {
    @Test void weightsRatesByDuration() {
        var rows=List.of(new WaterUsage.Reading("A",new BigDecimal("100"),10),new WaterUsage.Reading(" a ",new BigDecimal("50"),20));
        var total=WaterUsage.summarize(rows).get(0);
        assertEquals(2,total.events()); assertEquals(new BigDecimal("5.00"),total.litresPerMinute());
    }
    @Test void rejectsInvalidReading() {
        assertThrows(IllegalArgumentException.class,()->new WaterUsage.Reading("A",BigDecimal.ONE,0));
    }
    @Test void handlesEmptyRegister() { assertTrue(WaterUsage.summarize(List.of()).isEmpty()); }
}
