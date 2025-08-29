package com.sabhrant.processing.batch.file.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabhrant.processing.batch.file.service.PlatformReportService;
import com.sabhrant.processing.batch.file.service.ReportService;
import com.sabhrant.processing.batch.file.service.VirtualReportService;

@RestController
@RequestMapping("/reports")
public class ReportGenerationController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private PlatformReportService platformReportService;

    @Autowired
    private VirtualReportService virtualReportService;

    @PostMapping("/{region}")
    public ResponseEntity<String> generateReport(@PathVariable String region) {
        reportService.generateReportForRegion(region);
        return ResponseEntity.ok("Report started for region: " + region);
    }

    @PostMapping("platform/{region}")
    public ResponseEntity<String> generateReportUsingPlatformThreads(@PathVariable String region) {
        platformReportService.generateReportForRegion(region);
        return ResponseEntity.ok("Report generation started for region: " + region);
    }

    @PostMapping("virtual/{region}")
    public ResponseEntity<String> generateReportUsingVirtualThreads(@PathVariable String region) {
        virtualReportService.generateReportForRegion(region);
        return ResponseEntity.ok("Report generation started for region: " + region);
    }
}
