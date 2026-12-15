package com.smartagri.controller;
import com.smartagri.service.InventoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService service;
    public InventoryController(InventoryService service) { this.service = service; }
    @GetMapping
    public String list(@RequestParam(required=false) Long edit, Model model) {
        model.addAttribute("items", service.list());
        if (edit != null) model.addAttribute("editing", service.get(edit));
        return "inventory";
    }
    @PostMapping("/save")
    public String save(@RequestParam(required=false) Long id, @RequestParam String itemName, @RequestParam String category, @RequestParam Integer quantity, @RequestParam String unit, @RequestParam Integer reorderLevel) {
        service.save(id, itemName, category, quantity, unit, reorderLevel);
        return "redirect:/inventory";
    }
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/inventory";
    }
}
