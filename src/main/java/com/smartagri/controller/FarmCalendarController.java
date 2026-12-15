package com.smartagri.controller;
import com.smartagri.service.FarmCalendarService;
import com.smartagri.service.ReportPeriod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@Controller
public class FarmCalendarController {
    private final FarmCalendarService service;
    public FarmCalendarController(FarmCalendarService service) { this.service=service; }
    @GetMapping("/calendar")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(defaultValue="false") boolean includeCompleted,Model model) {
        model.addAttribute("calendar",api(from,to,includeCompleted)); return "calendar";
    }
    @GetMapping("/api/calendar") @ResponseBody
    public FarmCalendarService.Calendar api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(defaultValue="false") boolean includeCompleted) {
        var start=from==null?LocalDate.now():from;
        return service.calendar(new ReportPeriod(start,to==null?start.plusDays(30):to),includeCompleted);
    }
}
