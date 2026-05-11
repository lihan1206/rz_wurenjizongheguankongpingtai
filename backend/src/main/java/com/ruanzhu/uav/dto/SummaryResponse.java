package com.ruanzhu.uav.dto;

import java.util.List;

public record SummaryResponse(
        long droneCount,
        long onlineDroneCount,
        long taskCount,
        long runningTaskCount,
        long unreadAlertCount,
        long logCount,
        List<AlertPreview> recentAlerts
) {
    public record AlertPreview(Long id, String message, String status, String timestamp) {
    }
}
