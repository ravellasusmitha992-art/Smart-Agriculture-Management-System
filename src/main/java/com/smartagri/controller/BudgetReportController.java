package com.smartagri.controller;
import com.smartagri.service.BudgetReportService;
import com.smartagri.service.ReportPeriod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.math.BigDecimal;
@Controller
public class BudgetReportController {
    private final BudgetReportService service;
    public BudgetReportController(BudgetReportService service) { this.service=service; }
    @GetMapping("/budget-report")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(required=false) BigDecimal budget, Model model) {
        var period=period(from,to); model.addAttribute("period",period); model.addAttribute("budget",budget);
        if(budget!=null) model.addAttribute("report",service.report(period,budget));
        return "budget-report";
    }
    @GetMapping("/api/budget-report") @ResponseBody
    public BudgetReportService.Report api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,@RequestParam BigDecimal budget) {
        return service.report(period(from,to),budget);
    }
    private ReportPeriod period(LocalDate from,LocalDate to) {
        var end=to==null?LocalDate.now():to; return new ReportPeriod(from==null?end.withDayOfMonth(1):from,end);
    }
}
