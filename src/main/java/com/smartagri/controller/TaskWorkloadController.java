package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@RestController
public class TaskWorkloadController {
    private final TaskWorkloadService service;
    public TaskWorkloadController(TaskWorkloadService service) { this.service=service; }
    @GetMapping("/api/insights/task-workload")
    public TaskWorkload.Result report() { return service.report(); }
}
