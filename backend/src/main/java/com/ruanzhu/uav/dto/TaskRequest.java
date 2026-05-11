package com.ruanzhu.uav.dto;

import jakarta.validation.constraints.*;

public record TaskRequest(
        @NotBlank(message = "请输入任务名称")
        @Size(max = 100, message = "任务名称不能超过100个字符")
        String name,
        Long droneId,
        @NotBlank(message = "请输入航点信息")
        String waypointsJson,
        @NotNull(message = "请输入飞行高度")
        @Min(value = 1, message = "飞行高度必须大于0")
        Integer altitude,
        @NotBlank(message = "请输入开始时间")
        String startTime,
        @NotBlank(message = "请输入结束时间")
        String endTime,
        @NotBlank(message = "请选择任务状态")
        String status
) {
}
