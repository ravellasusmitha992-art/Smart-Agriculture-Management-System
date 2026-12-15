package com.smartagri.service;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class YieldQualityTest {
    private YieldQuality.Sample sample(String name,String total,String rejected){return new YieldQuality.Sample(name,new BigDecimal(total),new BigDecimal(rejected));}
    @Test void aggregatesWeightedRateAcrossBatches(){
        var row=YieldQuality.summarize(List.of(sample("Rice","10","5"),sample("rice","90","5"))).get(0);
        assertEquals(2,row.batches());assertEquals(new BigDecimal("90"),row.marketableKg());assertEquals(new BigDecimal("10.00"),row.rejectedPercent());
    }
    @Test void handlesEmptyAndZero(){assertTrue(YieldQuality.summarize(List.of()).isEmpty());assertEquals(new BigDecimal("0.00"),YieldQuality.percentage(BigDecimal.ZERO,BigDecimal.ZERO));}
    @Test void rejectsInvalidWeights(){assertThrows(IllegalArgumentException.class,()->YieldQuality.summarize(List.of(sample("Rice","3","4"))));}
}
