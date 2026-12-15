package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class InventoryExposureTest {
 @Test void separatesUnitsAndDoesNotTreatThresholdAsDeficit(){var r=InventoryExposure.calculate(List.of(new InventoryExposure.Entry("Seed","kg",2,10),new InventoryExposure.Entry("Oil","L",1,3),new InventoryExposure.Entry("Tools","pcs",4,4),new InventoryExposure.Entry("Bad","kg",null,4)));assertEquals(2,r.shortages().size());assertEquals(2,r.units().size());assertEquals(8L,r.units().get(0).deficit());assertEquals(1,r.invalidRecords());}
}
