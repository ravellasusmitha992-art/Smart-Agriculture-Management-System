package com.smartagri.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ReorderPolicyTest {
    @Test void roundsBufferUp() { assertEquals(4,ReorderPolicy.recommend(8,10,15).orderQuantity()); }
    @Test void healthyStockNeedsNoOrder() { assertEquals(0,ReorderPolicy.recommend(11,10,100).orderQuantity()); }
    @Test void zeroThresholdStillRecommendsOneUnit() { assertEquals(1,ReorderPolicy.recommend(0,0,0).orderQuantity()); }
    @Test void handlesLargeValues() { assertEquals(6442450941L,ReorderPolicy.recommend(0,Integer.MAX_VALUE,200).orderQuantity()); }
    @Test void rejectsInvalidBuffer() { assertThrows(IllegalArgumentException.class,()->ReorderPolicy.recommend(0,10,201)); }
}
