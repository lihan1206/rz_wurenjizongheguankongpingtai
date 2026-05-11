package com.ruanzhu.uav.service;

import com.ruanzhu.uav.dto.AlertUpdateRequest;
import com.ruanzhu.uav.entity.AlertLog;
import com.ruanzhu.uav.mapper.AlertMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final AlertMapper alertMapper;

    public AlertService(AlertMapper alertMapper) {
        this.alertMapper = alertMapper;
    }

    public List<AlertLog> list() {
        return alertMapper.findAll();
    }

    public void markRead(Long id, AlertUpdateRequest request) {
        if (!"read".equals(request.status())) {
            throw new IllegalArgumentException("仅支持标记为已读");
        }
        alertMapper.markAsRead(id);
    }

    public void delete(Long id) {
        alertMapper.deleteById(id);
    }

    public long countUnread() {
        return alertMapper.countUnread();
    }

    public long countAll() {
        return alertMapper.countAll();
    }
}
