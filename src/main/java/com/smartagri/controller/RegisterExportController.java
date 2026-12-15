package com.smartagri.controller;
import com.smartagri.service.RegisterExportService;
import com.smartagri.service.ReportPeriod;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
@RestController
@RequestMapping("/api/exports")
public class RegisterExportController {
    private final RegisterExportService service;
    public RegisterExportController(RegisterExportService service) { this.service=service; }
    @GetMapping("/expenses")
    public ResponseEntity<byte[]> expenses(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                                          @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        return download("expenses.csv",service.expenses(new ReportPeriod(from,to)));
    }
    @GetMapping("/harvests")
    public ResponseEntity<byte[]> harvests(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                                          @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        return download("harvests.csv",service.harvests(new ReportPeriod(from,to)));
    }
    private ResponseEntity<byte[]> download(String name,String csv) {
        return ResponseEntity.ok().contentType(new MediaType("text","csv",StandardCharsets.UTF_8))
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(name).build().toString())
            .cacheControl(CacheControl.noStore()).body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
