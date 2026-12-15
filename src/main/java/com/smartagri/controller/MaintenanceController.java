package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Controller
@RequestMapping("/equipment/{id}/maintenance")
public class MaintenanceController {
    private final EquipmentService equipment;
    private final MaintenanceService maintenance;
    public MaintenanceController(EquipmentService equipment,MaintenanceService maintenance){this.equipment=equipment;this.maintenance=maintenance;}
    @GetMapping
    public String page(@PathVariable Long id,Model model){
        model.addAttribute("asset",equipment.find(id));model.addAttribute("jobs",maintenance.list(id));return "maintenance";
    }
    @PostMapping
    public String save(@PathVariable Long id,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate due,@RequestParam String description){
        maintenance.schedule(id,due,description);return "redirect:/equipment/"+id+"/maintenance";
    }
}
