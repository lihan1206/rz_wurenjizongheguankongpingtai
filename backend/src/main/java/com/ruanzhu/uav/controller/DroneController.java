package com.ruanzhu.uav.controller;

import com.ruanzhu.uav.common.ApiResponse;
import com.ruanzhu.uav.dto.DroneRequest;
import com.ruanzhu.uav.entity.Drone;
import com.ruanzhu.uav.service.DroneService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drones")
public class DroneController {
    private final DroneService droneService;

    public DroneController(DroneService droneService) {
        this.droneService = droneService;
    }

    @GetMapping
    public ApiResponse<List<Drone>> list() {
        return ApiResponse.success(droneService.list());
    }

    @PostMapping
    public ApiResponse<Drone> create(@Valid @RequestBody DroneRequest request) {
        return ApiResponse.success("新增成功", droneService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Drone> update(@PathVariable Long id, @Valid @RequestBody DroneRequest request) {
        return ApiResponse.success("更新成功", droneService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        droneService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
