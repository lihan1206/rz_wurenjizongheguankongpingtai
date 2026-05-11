package com.ruanzhu.uav.service;

import com.ruanzhu.uav.dto.SummaryResponse;
import com.ruanzhu.uav.entity.AlertLog;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DashboardService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DroneService droneService;
    private final TaskService taskService;
    private final AlertService alertService;
    private final LogService logService;

    public DashboardService(DroneService droneService, TaskService taskService, AlertService alertService, LogService logService) {
        this.droneService = droneService;
        this.taskService = taskService;
        this.alertService = alertService;
        this.logService = logService;
    }

    public SummaryResponse summary(List<AlertLog> alerts) {
        List<SummaryResponse.AlertPreview> previews = alerts.stream()
                .limit(5)
                .map(alert -> new SummaryResponse.AlertPreview(
                        alert.getId(),
                        alert.getMessage(),
                        alert.getStatus(),
                        alert.getTimestamp() == null ? "" : FORMATTER.format(alert.getTimestamp())
                ))
                .toList();
        return new SummaryResponse(
                droneService.countAll(),
                droneService.countOnline(),
                taskService.countAll(),
                taskService.countRunning(),
                alertService.countUnread(),
                logService.countAll(),
                previews
        );
    }
}
