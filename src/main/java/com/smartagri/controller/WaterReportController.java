package com.smartagri.controller;
import com.smartagri.service.ReportPeriod;
import com.smartagri.service.WaterReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@Controller
public class WaterReportController {
    private final WaterReportService service;
    public WaterReportController(WaterReportService service) { this.service=service; }
    @GetMapping("/water-report")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model model) {
        model.addAttribute("report",api(from,to)); return "water-report";
    }
    @GetMapping("/api/water-report") @ResponseBody
    public WaterReportService.Report api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        var end=to==null?LocalDate.now():to;
        return service.report(new ReportPeriod(from==null?end.withDayOfMonth(1):from,end));
    }
}
