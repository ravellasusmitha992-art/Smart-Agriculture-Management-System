package com.smartagri.controller;
import com.smartagri.service.*;
import com.smartagri.model.FieldActivity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@Controller
public class FieldActivityController {
    private final FarmFieldService fields;
    private final FieldActivityService activities;
    public FieldActivityController(FarmFieldService fields,FieldActivityService activities){this.fields=fields;this.activities=activities;}
    private ReportPeriod period(LocalDate from,LocalDate to){
        var end=to==null?LocalDate.now():to;
        return new ReportPeriod(from==null?end.withDayOfMonth(1):from,end);
    }
    @GetMapping("/fields/{id}/activities")
    public String page(@PathVariable Long id,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model model){
        var range=period(from,to);
        model.addAttribute("field",fields.find(id));model.addAttribute("period",range);
        model.addAttribute("rows",activities.list(id,range));return "field-activities";
    }
    @GetMapping("/api/fields/{id}/activities") @ResponseBody
    public List<FieldActivity> api(@PathVariable Long id,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return activities.list(id,period(from,to));}
    @PostMapping("/fields/{id}/activities")
    public String save(@PathVariable Long id,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam String kind,@RequestParam String operator,@RequestParam String notes){
        activities.record(id,date,kind,operator,notes);
        return "redirect:/fields/"+id+"/activities?from="+date+"&to="+date;
    }
}
