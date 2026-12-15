package com.smartagri.controller;
import com.smartagri.service.*;
import com.smartagri.model.SoilObservation;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
@Controller
public class SoilObservationController {
    private final SoilObservationService service;
    public SoilObservationController(SoilObservationService service){this.service=service;}
    private ReportPeriod period(LocalDate from,LocalDate to){
        var end=to==null?LocalDate.now():to;
        return new ReportPeriod(from==null?end.withDayOfMonth(1):from,end);
    }
    @GetMapping("/soil-observations")
    public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model model){
        var period=period(from,to);model.addAttribute("period",period);model.addAttribute("rows",service.list(period));return "soil-observations";
    }
    @GetMapping("/api/soil-observations") @ResponseBody
    public List<SoilObservation> api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                                    @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.list(period(from,to));}
    @PostMapping("/soil-observations")
    public String record(@RequestParam String field,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
                         @RequestParam BigDecimal ph,@RequestParam(required=false) BigDecimal organicMatter,@RequestParam(defaultValue="") String notes){
        service.record(new SoilReading(field,date,ph,organicMatter,notes));return "redirect:/soil-observations?from="+date+"&to="+date;
    }
    @PostMapping("/soil-observations/{id}/delete")
    public String delete(@PathVariable Long id){service.delete(id);return "redirect:/soil-observations";}
}
