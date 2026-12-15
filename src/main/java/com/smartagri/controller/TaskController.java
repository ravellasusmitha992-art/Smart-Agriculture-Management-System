package com.smartagri.controller;
import com.smartagri.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service) { this.service = service; }
    @GetMapping
    public String list(@RequestParam(required=false) Long edit, Model model) {
        model.addAttribute("items", service.list());
        if (edit != null) model.addAttribute("editing", service.get(edit));
        return "tasks";
    }
    @PostMapping("/save")
    public String save(@RequestParam(required=false) Long id, @RequestParam String title, @RequestParam String assignedTo, @RequestParam String dueDate, @RequestParam String priority, @RequestParam String status) {
        service.save(id, title, assignedTo, dueDate, priority, status);
        return "redirect:/tasks";
    }
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/tasks";
    }
}
