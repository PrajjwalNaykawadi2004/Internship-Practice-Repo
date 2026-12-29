package com.student.StudentManagementAPI.repository;

import com.student.StudentManagementAPI.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

public interface AuditLogRepository
        extends Repository<AuditLog, Long> {

    AuditLog save(AuditLog auditLog);

    Page<AuditLog> findAll(Pageable pageable);

    Page<AuditLog> findByUsernameContainingIgnoreCase(
            String username,
            Pageable pageable
    );

    Page<AuditLog> findByActionIgnoreCase(
            String action,
            Pageable pageable
    );

    Page<AuditLog> findByUsernameContainingIgnoreCaseAndActionIgnoreCase(
            String username,
            String action,
            Pageable pageable
    );
}