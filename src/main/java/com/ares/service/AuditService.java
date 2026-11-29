package com.ares.service;

import com.ares.model.AuditLog;
import com.ares.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository audits;

    public AuditService(AuditLogRepository audits) {
        this.audits = audits;
    }

    public void record(String actor, String action, String targetType, Object targetId, String detail) {
        String safeActor = (actor == null || actor.isBlank()) ? "system" : actor;
        String safeDetail = detail != null && detail.length() > 490 ? detail.substring(0, 490) : detail;
        audits.save(new AuditLog(safeActor, action, targetType, targetId == null ? "" : String.valueOf(targetId), safeDetail));
    }
}
