package com.ruanzhu.uav.service;

import com.ruanzhu.uav.dto.TaskRequest;
import com.ruanzhu.uav.entity.FlightTask;
import com.ruanzhu.uav.mapper.TaskMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TaskService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    public List<FlightTask> list() {
        return taskMapper.findAll();
    }

    public FlightTask get(Long id) {
        FlightTask task = taskMapper.findById(id);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在");
        }
        return task;
    }

    public FlightTask create(TaskRequest request) {
        FlightTask task = new FlightTask();
        task.setName(request.name());
        task.setDroneId(request.droneId());
        task.setWaypointsJson(request.waypointsJson());
        task.setAltitude(request.altitude());
        task.setStartTime(LocalDateTime.parse(request.startTime(), FORMATTER));
        task.setEndTime(LocalDateTime.parse(request.endTime(), FORMATTER));
        task.setStatus(request.status());
        task.setCreatedAt(LocalDateTime.now());
        taskMapper.insert(task);
        return task;
    }

    public FlightTask update(Long id, TaskRequest request) {
        FlightTask task = get(id);
        task.setName(request.name());
        task.setDroneId(request.droneId());
        task.setWaypointsJson(request.waypointsJson());
        task.setAltitude(request.altitude());
        task.setStartTime(LocalDateTime.parse(request.startTime(), FORMATTER));
        task.setEndTime(LocalDateTime.parse(request.endTime(), FORMATTER));
        task.setStatus(request.status());
        taskMapper.update(task);
        return taskMapper.findById(id);
    }

    public void delete(Long id) {
        get(id);
        taskMapper.deleteById(id);
    }

    public long countAll() {
        return taskMapper.countAll();
    }

    public long countRunning() {
        return taskMapper.countRunning();
    }
}
