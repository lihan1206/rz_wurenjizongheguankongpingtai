package com.ruanzhu.uav.dto;

import jakarta.validation.constraints.NotBlank;

public record AlertUpdateRequest(
        @NotBlank(message = "状态不能为空")
        String status
) {
}
