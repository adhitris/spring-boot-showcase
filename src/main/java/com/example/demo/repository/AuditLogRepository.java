package com.example.demo.repository;

import com.example.demo.entity.AuditLog;
import com.example.demo.entity.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Find audit logs by entity
    List<AuditLog> findByEntityNameAndEntityIdOrderByTimestampDesc(String entityName, Long entityId);

    // Find audit logs by user
    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);

    // Find audit logs by action
    List<AuditLog> findByActionOrderByTimestampDesc(AuditAction action);

    // Find audit logs by entity name
    List<AuditLog> findByEntityNameOrderByTimestampDesc(String entityName);

    // Find audit logs within date range
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime startDate, LocalDateTime endDate);

    // Find audit logs by entity and action
    List<AuditLog> findByEntityNameAndActionOrderByTimestampDesc(String entityName, AuditAction action);

    // Find audit logs by user and action
    List<AuditLog> findByUsernameAndActionOrderByTimestampDesc(String username, AuditAction action);

    // Get paginated audit logs
    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    // Custom query to find recent activities
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentActivities(@Param("since") LocalDateTime since);

    // Custom query to find user activities within date range
    @Query("SELECT a FROM AuditLog a WHERE a.username = :username AND a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    List<AuditLog> findUserActivitiesBetween(@Param("username") String username, 
                                           @Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    // Count activities by action
    @Query("SELECT a.action, COUNT(a) FROM AuditLog a GROUP BY a.action")
    List<Object[]> countByAction();

    // Find failed login attempts
    @Query("SELECT a FROM AuditLog a WHERE a.action = 'LOGIN_FAILED' AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLog> findFailedLoginsSince(@Param("since") LocalDateTime since);
}
