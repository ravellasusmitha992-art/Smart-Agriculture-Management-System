package com.smartagri.controller;
import com.smartagri.service.FarmerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/farmers")
public class FarmerController {
    private final FarmerService service;
    public FarmerController(FarmerService service) { this.service = service; }
    @GetMapping
    public String list(@RequestParam(required=false) Long edit, Model model) {
        model.addAttribute("items", service.list());
        if (edit != null) model.addAttribute("editing", service.get(edit));
        return "farmers";
    }
    @PostMapping("/save")
    public String save(@RequestParam(required=false) Long id, @RequestParam String name, @RequestParam String phone, @RequestParam String village, @RequestParam String landSize, @RequestParam String email) {
        service.save(id, name, phone, village, landSize, email);
        return "redirect:/farmers";
    }
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/farmers";
    }
}
