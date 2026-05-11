package com.ruanzhu.uav.dto;

import jakarta.validation.constraints.NotNull;

public record FlightLogRequest(
        @NotNull(message = "请选择任务")
        Long taskId,
        @NotNull(message = "请输入纬度")
        Double lat,
        @NotNull(message = "请输入经度")
        Double lng,
        @NotNull(message = "请输入高度")
        Integer altitude,
        String timestamp
) {
}
