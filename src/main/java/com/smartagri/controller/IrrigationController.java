package com.smartagri.controller;
import com.smartagri.service.IrrigationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Controller
@RequestMapping("/irrigation")
public class IrrigationController {
    private final IrrigationService service;
    public IrrigationController(IrrigationService service) { this.service = service; }
    @GetMapping public String list(@RequestParam(required=false) Long edit, Model model) {
        var records = service.list();
        model.addAttribute("items", records);
        model.addAttribute("total", service.total(records));
        if (edit != null) model.addAttribute("editing", service.get(edit));
        return "irrigation";
    }
    @PostMapping("/save") public String save(@RequestParam(required=false) Long id, @RequestParam String fieldName, @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate wateringDate, @RequestParam BigDecimal litres, @RequestParam Integer durationMinutes) {
        service.save(id, fieldName, wateringDate, litres, durationMinutes); return "redirect:/irrigation";
    }
    @PostMapping("/delete/{id}") public String delete(@PathVariable Long id) {
        service.delete(id); return "redirect:/irrigation";
    }
}
