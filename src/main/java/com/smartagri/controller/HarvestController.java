package com.smartagri.controller;
import com.smartagri.service.HarvestService;
import com.smartagri.service.ReportPeriod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.math.BigDecimal;

@Controller
public class HarvestController {
    private final HarvestService service;
    public HarvestController(HarvestService service) { this.service = service; }
    @GetMapping("/harvests")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, @RequestParam(required=false) Long edit, Model model) {
        var period = period(from,to);
        model.addAttribute("period",period);
        model.addAttribute("register",service.register(period));
        if(edit!=null) model.addAttribute("editing",service.get(edit));
        return "harvests";
    }
    @GetMapping("/api/harvests") @ResponseBody
    public HarvestService.Register api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.register(period(from,to));
    }
    @PostMapping("/harvests")
    public String record(@RequestParam(required=false) Long id, @RequestParam String crop, @RequestParam String field,
                         @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
                         @RequestParam BigDecimal total, @RequestParam BigDecimal rejected) {
        service.save(id,crop,field,date,total,rejected);
        return "redirect:/harvests?from=" + date + "&to=" + date;
    }
    @PostMapping("/harvests/delete/{id}")
    public String delete(@PathVariable Long id) {
        var date=service.delete(id);
        return "redirect:/harvests?from=" + date + "&to=" + date;
    }
    private ReportPeriod period(LocalDate from, LocalDate to) {
        var end = to == null ? LocalDate.now() : to;
        return new ReportPeriod(from == null ? end.withDayOfMonth(1) : from,end);
    }
}
