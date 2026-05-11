package com.ruanzhu.uav.service;

import com.ruanzhu.uav.dto.DroneRequest;
import com.ruanzhu.uav.entity.Drone;
import com.ruanzhu.uav.mapper.DroneMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DroneService {
    private final DroneMapper droneMapper;

    public DroneService(DroneMapper droneMapper) {
        this.droneMapper = droneMapper;
    }

    public List<Drone> list() {
        return droneMapper.findAll();
    }

    public Drone get(Long id) {
        Drone drone = droneMapper.findById(id);
        if (drone == null) {
            throw new IllegalArgumentException("无人机不存在");
        }
        return drone;
    }

    public Drone create(DroneRequest request) {
        Drone drone = new Drone();
        drone.setDroneId(request.droneId());
        drone.setModel(request.model());
        drone.setStatus(request.status());
        drone.setLocationLat(request.locationLat());
        drone.setLocationLng(request.locationLng());
        drone.setBattery(request.battery());
        drone.setCreatedAt(LocalDateTime.now());
        drone.setUpdatedAt(LocalDateTime.now());
        droneMapper.insert(drone);
        return drone;
    }

    public Drone update(Long id, DroneRequest request) {
        Drone drone = get(id);
        drone.setDroneId(request.droneId());
        drone.setModel(request.model());
        drone.setStatus(request.status());
        drone.setLocationLat(request.locationLat());
        drone.setLocationLng(request.locationLng());
        drone.setBattery(request.battery());
        drone.setUpdatedAt(LocalDateTime.now());
        droneMapper.update(drone);
        return droneMapper.findById(id);
    }

    public void delete(Long id) {
        get(id);
        droneMapper.deleteById(id);
    }

    public long countAll() {
        return droneMapper.countAll();
    }

    public long countOnline() {
        return droneMapper.countOnline();
    }
}
