package com.ares.repository;

import com.ares.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop200ByOrderByIdDesc();
    List<AuditLog> findByActorIgnoreCaseOrderByIdDesc(String actor);
}
