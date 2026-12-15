package com.smartagri.controller;
import com.smartagri.service.ReplenishmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@Controller
public class ReplenishmentController {
    private final ReplenishmentService service;
    public ReplenishmentController(ReplenishmentService service) { this.service=service; }
    @GetMapping("/replenishment")
    public String page(@RequestParam(defaultValue="25") int buffer, Model model) {
        model.addAttribute("lines",service.plan(buffer));
        model.addAttribute("buffer",buffer);
        return "replenishment";
    }
    @GetMapping("/api/replenishment") @ResponseBody
    public List<ReplenishmentService.Line> api(@RequestParam(defaultValue="25") int buffer) { return service.plan(buffer); }
}
