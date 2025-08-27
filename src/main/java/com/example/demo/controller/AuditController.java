package com.example.demo.controller;

import com.example.demo.entity.AuditAction;
import com.example.demo.entity.AuditLog;
import com.example.demo.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/audit")
@PreAuthorize("hasRole('ADMIN')") // Only admins can view audit logs
public class AuditController {

    @Autowired
    private AuditService auditService;

    @GetMapping
    public String viewAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLog> auditLogs = auditService.getAllAuditLogs(pageable);
        
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", auditLogs.getTotalPages());
        model.addAttribute("totalElements", auditLogs.getTotalElements());
        
        return "audit/audit-logs";
    }

    @GetMapping("/entity/{entityName}/{entityId}")
    public String viewEntityAuditTrail(
            @PathVariable String entityName,
            @PathVariable Long entityId,
            Model model) {
        
        List<AuditLog> auditLogs = auditService.getEntityAuditTrail(entityName, entityId);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("entityName", entityName);
        model.addAttribute("entityId", entityId);
        
        return "audit/entity-audit-trail";
    }

    @GetMapping("/user/{username}")
    public String viewUserAuditTrail(@PathVariable String username, Model model) {
        List<AuditLog> auditLogs = auditService.getUserAuditTrail(username);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("username", username);
        
        return "audit/user-audit-trail";
    }

    @GetMapping("/action/{action}")
    public String viewAuditLogsByAction(@PathVariable AuditAction action, Model model) {
        List<AuditLog> auditLogs = auditService.getAuditLogsByAction(action);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("action", action);
        
        return "audit/action-audit-logs";
    }

    @GetMapping("/recent")
    public String viewRecentActivities(
            @RequestParam(defaultValue = "24") int hours,
            Model model) {
        
        List<AuditLog> auditLogs = auditService.getRecentActivities(hours);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("hours", hours);
        
        return "audit/recent-activities";
    }

    @GetMapping("/failed-logins")
    public String viewFailedLogins(
            @RequestParam(defaultValue = "24") int hours,
            Model model) {
        
        List<AuditLog> auditLogs = auditService.getFailedLoginAttempts(hours);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("hours", hours);
        
        return "audit/failed-logins";
    }

    @GetMapping("/search")
    public String searchAuditLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String entityName,
            @RequestParam(defaultValue = "24") int hours,
            Model model) {
        
        List<AuditLog> auditLogs = null;
        
        // Priority order for search criteria
        if (startDate != null && endDate != null) {
            auditLogs = auditService.getAuditLogsBetween(startDate, endDate);
        } else if (username != null && !username.trim().isEmpty()) {
            auditLogs = auditService.getUserAuditTrail(username);
        } else if (action != null) {
            auditLogs = auditService.getAuditLogsByAction(action);
        } else if (entityName != null && !entityName.trim().isEmpty()) {
            auditLogs = auditService.getAuditLogsByEntityName(entityName);
        } else {
            // Default to recent activities based on hours parameter
            auditLogs = auditService.getRecentActivities(hours);
        }
        
        // Apply additional filtering if multiple criteria are provided
        if (auditLogs != null) {
            if (username != null && !username.trim().isEmpty() && (startDate != null || action != null || entityName != null)) {
                auditLogs = auditLogs.stream()
                    .filter(log -> username.equals(log.getUsername()))
                    .collect(java.util.stream.Collectors.toList());
            }
            if (action != null && (startDate != null || username != null || entityName != null)) {
                auditLogs = auditLogs.stream()
                    .filter(log -> action.equals(log.getAction()))
                    .collect(java.util.stream.Collectors.toList());
            }
            if (entityName != null && !entityName.trim().isEmpty() && (startDate != null || username != null || action != null)) {
                auditLogs = auditLogs.stream()
                    .filter(log -> entityName.equals(log.getEntityName()))
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        model.addAttribute("auditLogs", auditLogs != null ? auditLogs : java.util.Collections.emptyList());
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("username", username);
        model.addAttribute("action", action);
        model.addAttribute("entityName", entityName);
        model.addAttribute("hours", hours);
        model.addAttribute("actions", AuditAction.values());
        
        return "audit/search-results";
    }
}
