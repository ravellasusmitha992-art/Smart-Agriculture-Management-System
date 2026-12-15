package com.smartagri.controller;
import com.smartagri.service.CropService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/crops")
public class CropController {
    private final CropService service;
    public CropController(CropService service) { this.service = service; }
    @GetMapping
    public String list(@RequestParam(required=false) Long edit, Model model) {
        model.addAttribute("items", service.list());
        if (edit != null) model.addAttribute("editing", service.get(edit));
        return "crops";
    }
    @PostMapping("/save")
    public String save(@RequestParam(required=false) Long id, @RequestParam String name, @RequestParam String season, @RequestParam String sowingDate, @RequestParam String status, @RequestParam String farmerName) {
        service.save(id, name, season, sowingDate, status, farmerName);
        return "redirect:/crops";
    }
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/crops";
    }
}
