package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@RestController
public class BuyerConcentrationController {
    private final BuyerConcentrationService service;
    public BuyerConcentrationController(BuyerConcentrationService service) { this.service=service; }
    @GetMapping("/api/insights/buyer-concentration")
    public BuyerConcentration.Result report(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) { return service.report(new ReportPeriod(from,to)); }
}
