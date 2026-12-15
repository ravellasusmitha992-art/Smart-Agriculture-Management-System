package com.smartagri.controller;
import com.smartagri.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
@RestController
public class CropPipelineController {
    private final CropPipelineService service;
    public CropPipelineController(CropPipelineService service) { this.service=service; }
    @GetMapping("/api/insights/crop-pipeline")
    public CropPipeline.Result report() { return service.report(); }
}
