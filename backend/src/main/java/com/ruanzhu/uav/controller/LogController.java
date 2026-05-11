package com.ruanzhu.uav.controller;

import com.ruanzhu.uav.common.ApiResponse;
import com.ruanzhu.uav.dto.FlightLogRequest;
import com.ruanzhu.uav.entity.FlightLog;
import com.ruanzhu.uav.service.LogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {
    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping
    public ApiResponse<List<FlightLog>> list(@RequestParam(required = false) Long taskId) {
        return ApiResponse.success(logService.list(taskId));
    }

    @PostMapping
    public ApiResponse<FlightLog> create(@Valid @RequestBody FlightLogRequest request) {
        return ApiResponse.success("新增成功", logService.create(request));
    }
}
