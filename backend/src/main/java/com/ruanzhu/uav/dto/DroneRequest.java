package com.ruanzhu.uav.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record DroneRequest(
        @NotBlank(message = "请输入无人机编号")
        @Size(max = 20, message = "无人机编号不能超过20个字符")
        String droneId,
        @NotBlank(message = "请输入型号")
        @Size(max = 50, message = "型号不能超过50个字符")
        String model,
        @NotBlank(message = "请选择状态")
        String status,
        @NotNull(message = "请输入纬度")
        BigDecimal locationLat,
        @NotNull(message = "请输入经度")
        BigDecimal locationLng,
        @NotNull(message = "请输入电量")
        @Min(value = 0, message = "电量不能小于0")
        @Max(value = 100, message = "电量不能大于100")
        Integer battery
) {
}
