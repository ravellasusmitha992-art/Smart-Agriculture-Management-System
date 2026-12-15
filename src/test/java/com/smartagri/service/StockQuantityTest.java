package com.smartagri.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StockQuantityTest {
    @Test void receivesAndIssuesStock(){assertEquals(15,StockQuantity.adjust(10,5));assertEquals(0,StockQuantity.adjust(10,-10));}
    @Test void rejectsInsufficientStock(){assertThrows(IllegalArgumentException.class,()->StockQuantity.adjust(2,-3));}
    @Test void rejectsOverflow(){assertThrows(IllegalArgumentException.class,()->StockQuantity.adjust(Integer.MAX_VALUE,1));}
    @Test void rejectsInvalidAdjustments(){assertThrows(IllegalArgumentException.class,()->StockQuantity.adjust(null,1));assertThrows(IllegalArgumentException.class,()->StockQuantity.adjust(1,0));}
}
