package com.smartagri.service;
import com.smartagri.model.FarmSale;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class SaleInputTest {
    @Test void normalizesNamesAndRoundsRevenue(){
        var input=new SaleInput(" Rice "," Buyer ",LocalDate.now(),new BigDecimal("1.25"),new BigDecimal("10.25"));
        assertEquals("Rice",input.crop());assertEquals("Buyer",input.buyer());
        assertEquals(new BigDecimal("12.81"),new FarmSale(input.crop(),input.buyer(),input.date(),input.quantityKg(),input.pricePerKg()).getRevenue());
    }
    @Test void rejectsFutureDatesAndInvalidNumbers(){
        assertThrows(IllegalArgumentException.class,()->new SaleInput("Rice","Buyer",LocalDate.now().plusDays(1),BigDecimal.ONE,BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,()->new SaleInput("Rice","Buyer",LocalDate.now(),BigDecimal.ZERO,BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,()->new SaleInput("Rice","Buyer",LocalDate.now(),BigDecimal.ONE,new BigDecimal("0.001")));
    }
}
