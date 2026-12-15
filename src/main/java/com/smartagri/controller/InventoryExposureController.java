package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@RestController
public class InventoryExposureController {
    private final InventoryExposureService service;
    public InventoryExposureController(InventoryExposureService service) { this.service=service; }
    @GetMapping("/api/insights/inventory-shortage")
    public InventoryExposure.Result report() { return service.report(); }
}
