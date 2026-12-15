package com.smartagri.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class InputRulesTest {
 @Test void requiredTrims(){ assertEquals("Paddy", InputRules.required(" Paddy ", "Crop")); }
 @Test void rejectsBlank(){ assertThrows(IllegalArgumentException.class, () -> InputRules.required(" ", "Crop")); }
 @Test void rejectsLongText(){ assertThrows(IllegalArgumentException.class, () -> InputRules.optional("a".repeat(201), "Name")); }
 @Test void rejectsInvalidDates(){ assertThrows(IllegalArgumentException.class, () -> InputRules.date("2026-02-30", "Date")); }
 @Test void rejectsNegativeStock(){ assertThrows(IllegalArgumentException.class, () -> InputRules.nonnegative(-1, "Stock")); }
 @Test void rejectsInvalidEmail(){ assertThrows(IllegalArgumentException.class, () -> InputRules.email("bad")); }
 @Test void rejectsUnknownChoice(){ assertThrows(IllegalArgumentException.class, () -> InputRules.choice("other", "Season", "Rabi")); }
}
