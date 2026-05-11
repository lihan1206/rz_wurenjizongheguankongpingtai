package com.ruanzhu.uav.controller;

import com.ruanzhu.uav.common.ApiResponse;
import com.ruanzhu.uav.dto.TaskRequest;
import com.ruanzhu.uav.entity.FlightTask;
import com.ruanzhu.uav.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ApiResponse<List<FlightTask>> list() {
        return ApiResponse.success(taskService.list());
    }

    @PostMapping
    public ApiResponse<FlightTask> create(@Valid @RequestBody TaskRequest request) {
        return ApiResponse.success("新增成功", taskService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<FlightTask> update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return ApiResponse.success("更新成功", taskService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
