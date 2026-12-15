package com.smartagri.service;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class CsvExportTest {
    @Test void escapesQuotesAndCommas() { assertEquals("\"A,B\",\"C\"\"D\"\r\n",CsvExport.row(List.of("A,B","C\"D"))); }
    @Test void neutralizesFormulaCellsButKeepsNumbers() {
        assertEquals("\"'  =1+1\",\"-2\"\r\n",CsvExport.row(List.of("  =1+1",new BigDecimal("-2"))));
        assertEquals("\"'@SUM(A1)\"",CsvExport.cell("@SUM(A1)"));
    }
    @Test void nullIsEmpty() { assertEquals("\"\"\r\n",CsvExport.row(Arrays.asList((Object)null))); }
}
