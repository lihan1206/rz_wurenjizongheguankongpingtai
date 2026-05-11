package com.ruanzhu.uav.controller;

import com.ruanzhu.uav.common.ApiResponse;
import com.ruanzhu.uav.dto.SummaryResponse;
import com.ruanzhu.uav.service.AlertService;
import com.ruanzhu.uav.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;
    private final AlertService alertService;

    public DashboardController(DashboardService dashboardService, AlertService alertService) {
        this.dashboardService = dashboardService;
        this.alertService = alertService;
    }

    @GetMapping("/summary")
    public ApiResponse<SummaryResponse> summary() {
        return ApiResponse.success(dashboardService.summary(alertService.list()));
    }
}
