package com.placementtracker.backend.controller;

import com.placementtracker.backend.dto.DashboardStatsResponse;
import com.placementtracker.backend.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final ReportService reportService;

    public DashboardController(ReportService reportService) {
        this.reportService = reportService;
    }

    // TODO: secure with ADMIN role check
    @GetMapping("/stats")
    public DashboardStatsResponse stats() {
        return reportService.dashboardStats();
    }
}
