package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CropPipelineTest {
 @Test void retainsUnknownLegacyStatesAndMissingDates(){var r=CropPipeline.calculate(List.of(new CropPipeline.Entry("Rabi","Growing","2025-01-01"),new CropPipeline.Entry("rabi",null,""),new CropPipeline.Entry("Rabi","Harvested","2025-02-01")));assertEquals(3,r.total());assertEquals(1,r.seasons().get(0).growing());assertEquals(1,r.seasons().get(0).other());assertEquals(1,r.seasons().get(0).missingDate());}
}
