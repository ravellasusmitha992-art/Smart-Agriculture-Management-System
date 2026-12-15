package com.smartagri.controller;

import com.smartagri.service.OperationsReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@Controller
public class OperationsReportController {
    private final OperationsReportService service;
    public OperationsReportController(OperationsReportService service) { this.service = service; }

    @GetMapping("/operations-report")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, Model model) {
        model.addAttribute("report", report(from, to));
        return "operations-report";
    }

    @GetMapping("/api/operations")
    @ResponseBody
    public ResponseEntity<?> api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        try { return ResponseEntity.ok(report(from, to)); }
        catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage())); }
    }

    private OperationsReportService.Report report(LocalDate from, LocalDate to) {
        LocalDate end = to == null ? LocalDate.now() : to;
        return service.summarize(from == null ? end.withDayOfMonth(1) : from, end);
    }
}
