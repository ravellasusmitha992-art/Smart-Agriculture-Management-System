package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@RestController
public class IrrigationFlowController {
    private final IrrigationFlowService service;
    public IrrigationFlowController(IrrigationFlowService service) { this.service=service; }
    @GetMapping("/api/insights/irrigation-flow")
    public IrrigationFlow.Result report(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) { return service.report(new ReportPeriod(from,to)); }
}
