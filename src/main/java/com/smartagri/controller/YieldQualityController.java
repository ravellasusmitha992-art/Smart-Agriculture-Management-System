package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;
@Controller
public class YieldQualityController {
    private final YieldQualityService service;
    public YieldQualityController(YieldQualityService service){this.service=service;}
    private ReportPeriod period(LocalDate from,LocalDate to){
        LocalDate end=to==null?LocalDate.now():to;
        return new ReportPeriod(from==null?end.withDayOfMonth(1):from,end);
    }
    @GetMapping("/yield-quality")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model model){
        var period=period(from,to);model.addAttribute("period",period);model.addAttribute("rows",service.report(period));return "yield-quality";
    }
    @GetMapping("/api/yield-quality") @ResponseBody
    public List<YieldQuality.Row> api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                                      @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.report(period(from,to));}
}
