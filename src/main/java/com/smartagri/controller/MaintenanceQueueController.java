package com.smartagri.controller;
import com.smartagri.service.MaintenanceQueueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
public class MaintenanceQueueController {
    private final MaintenanceQueueService queue;
    public MaintenanceQueueController(MaintenanceQueueService queue){this.queue=queue;}
    @GetMapping("/maintenance-queue")
    public String page(@RequestParam(defaultValue="30") int days,Model model){
        var rows=queue.due(LocalDate.now(),days);model.addAttribute("rows",rows);model.addAttribute("days",days);
        model.addAttribute("overdue",rows.stream().filter(MaintenanceQueueService.Row::overdue).count());return "maintenance-queue";
    }
    @GetMapping("/api/maintenance-queue") @ResponseBody
    public List<MaintenanceQueueService.Row> api(@RequestParam(defaultValue="30") int days){return queue.due(LocalDate.now(),days);}
}
