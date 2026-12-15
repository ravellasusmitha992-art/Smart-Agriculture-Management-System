package com.smartagri.service;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class CsvExport {
    private CsvExport() {}
    public static String row(List<?> cells) {
        return cells.stream().map(CsvExport::cell).collect(Collectors.joining(",")) + "\r\n";
    }
    static String cell(Object value) {
        String text=Objects.toString(value, "");
        // Prefix text that a spreadsheet may interpret as an executable formula.
        if(value instanceof CharSequence && !text.isEmpty()) {
            String stripped=text.stripLeading();
            char first=text.charAt(0);
            if(first=='\t' || first=='\r' || first=='\n' || (!stripped.isEmpty() && "=+-@".indexOf(stripped.charAt(0))>=0)) text="'"+text;
        }
        return "\"" + text.replace("\"","\"\"") + "\"";
    }
}
