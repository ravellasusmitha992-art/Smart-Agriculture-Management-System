package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@Controller
public class SalesReportController {
    private final SalesReportService service;
    public SalesReportController(SalesReportService service){this.service=service;}
    @GetMapping("/sales-report") public String page(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model model){
        var period=new ReportPeriod(from,to);model.addAttribute("period",period);model.addAttribute("report",service.report(period));return "sales-report";
    }
    @GetMapping("/api/sales-report") @ResponseBody public SalesSummary api(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.report(new ReportPeriod(from,to));}
}
