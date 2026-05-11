package com.ruanzhu.uav.service;

import com.ruanzhu.uav.dto.FlightLogRequest;
import com.ruanzhu.uav.entity.FlightLog;
import com.ruanzhu.uav.mapper.FlightLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class LogService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FlightLogMapper flightLogMapper;

    public LogService(FlightLogMapper flightLogMapper) {
        this.flightLogMapper = flightLogMapper;
    }

    public List<FlightLog> list(Long taskId) {
        if (taskId == null) {
            return flightLogMapper.findAll();
        }
        return flightLogMapper.findByTaskId(taskId);
    }

    public FlightLog create(FlightLogRequest request) {
        FlightLog log = new FlightLog();
        log.setTaskId(request.taskId());
        log.setLat(request.lat());
        log.setLng(request.lng());
        log.setAltitude(request.altitude());
        log.setTimestamp(request.timestamp() == null || request.timestamp().isBlank()
                ? LocalDateTime.now()
                : LocalDateTime.parse(request.timestamp(), FORMATTER));
        flightLogMapper.insert(log);
        return log;
    }

    public long countAll() {
        return flightLogMapper.countAll();
    }
}
