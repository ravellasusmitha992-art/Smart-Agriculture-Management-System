package com.smartagri.controller;
import com.smartagri.service.*;
import com.smartagri.model.PlantingPlan;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/fields/{fieldId}/planting")
public class PlantingPlanController {
    private final FarmFieldService fields;
    private final PlantingPlanService plans;
    public PlantingPlanController(FarmFieldService fields,PlantingPlanService plans){this.fields=fields;this.plans=plans;}
    @GetMapping
    public String page(@PathVariable Long fieldId,Model model){
        model.addAttribute("field",fields.find(fieldId));model.addAttribute("rows",plans.list(fieldId));return "planting-plans";
    }
    @GetMapping("/data") @ResponseBody
    public List<PlantingPlan> data(@PathVariable Long fieldId){return plans.list(fieldId);}
    @PostMapping
    public String create(@PathVariable Long fieldId,@RequestParam String crop,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate expectedHarvest){
        plans.schedule(fieldId,crop,date,expectedHarvest);return redirect(fieldId);
    }
    @PostMapping("/{planId}/planted")
    public String plant(@PathVariable Long fieldId,@PathVariable Long planId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate actual){
        plans.planted(fieldId,planId,actual);return redirect(fieldId);
    }
    @PostMapping("/{planId}/cancel")
    public String cancel(@PathVariable Long fieldId,@PathVariable Long planId){plans.cancel(fieldId,planId);return redirect(fieldId);}
    private String redirect(Long id){return "redirect:/fields/"+id+"/planting";}
}
