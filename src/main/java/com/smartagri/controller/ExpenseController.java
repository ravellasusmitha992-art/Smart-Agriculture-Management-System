package com.smartagri.controller;
import com.smartagri.service.ExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Controller
@RequestMapping("/expenses")
public class ExpenseController {
    private final ExpenseService service;
    public ExpenseController(ExpenseService service) { this.service = service; }
    @GetMapping public String list(@RequestParam(required=false) Long edit, Model model) {
        var records = service.list();
        model.addAttribute("items", records);
        model.addAttribute("total", service.total(records));
        if (edit != null) model.addAttribute("editing", service.get(edit));
        return "expenses";
    }
    @PostMapping("/save") public String save(@RequestParam(required=false) Long id, @RequestParam String description, @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate expenseDate, @RequestParam BigDecimal amount, @RequestParam String category) {
        service.save(id, description, expenseDate, amount, category); return "redirect:/expenses";
    }
    @PostMapping("/delete/{id}") public String delete(@PathVariable Long id) {
        service.delete(id); return "redirect:/expenses";
    }
}
