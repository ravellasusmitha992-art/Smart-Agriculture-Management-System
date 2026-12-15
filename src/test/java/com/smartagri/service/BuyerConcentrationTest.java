package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BuyerConcentrationTest {
 @Test void groupsBuyerNamesAndMeasuresDependence(){
  var r=BuyerConcentration.calculate(List.of(new BuyerConcentration.Entry("Mill",BigDecimal.valueOf(30)),new BuyerConcentration.Entry("mill",BigDecimal.valueOf(20)),new BuyerConcentration.Entry("Shop",BigDecimal.valueOf(50))));
  assertEquals(2,r.buyers().size()); assertEquals(new BigDecimal("5000.00"),r.concentrationIndex());
 }
 @Test void emptyRegisterHasNoConcentration(){assertEquals(new BigDecimal("0.00"),BuyerConcentration.calculate(List.of()).concentrationIndex());}
}
