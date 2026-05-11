package com.ruanzhu.uav.controller;

import com.ruanzhu.uav.common.ApiResponse;
import com.ruanzhu.uav.dto.AlertUpdateRequest;
import com.ruanzhu.uav.entity.AlertLog;
import com.ruanzhu.uav.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ApiResponse<List<AlertLog>> list() {
        return ApiResponse.success(alertService.list());
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id, @Valid @RequestBody AlertUpdateRequest request) {
        alertService.markRead(id, request);
        return ApiResponse.success("已标记为已读", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        alertService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
