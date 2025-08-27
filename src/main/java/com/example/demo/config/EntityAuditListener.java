package com.example.demo.config;

import com.example.demo.entity.AuditAction;
import com.example.demo.service.AuditService;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class EntityAuditListener {

    private static ApplicationContext applicationContext;

    @Autowired
    public void setApplicationContext(ApplicationContext context) {
        EntityAuditListener.applicationContext = context;
    }

    @PostPersist
    public void postPersist(Object entity) {
        if (isAuditableEntity(entity)) {
            AuditService auditService = getAuditService();
            if (auditService != null) {
                String entityName = entity.getClass().getSimpleName();
                Long entityId = getEntityId(entity);
                auditService.logEntityChange(entityName, entityId, AuditAction.CREATE, null, entity);
            }
        }
    }

    @PostUpdate
    public void postUpdate(Object entity) {
        if (isAuditableEntity(entity)) {
            AuditService auditService = getAuditService();
            if (auditService != null) {
                String entityName = entity.getClass().getSimpleName();
                Long entityId = getEntityId(entity);
                auditService.logEntityChange(entityName, entityId, AuditAction.UPDATE, null, entity);
            }
        }
    }

    @PostRemove
    public void postRemove(Object entity) {
        if (isAuditableEntity(entity)) {
            AuditService auditService = getAuditService();
            if (auditService != null) {
                String entityName = entity.getClass().getSimpleName();
                Long entityId = getEntityId(entity);
                auditService.logEntityChange(entityName, entityId, AuditAction.DELETE, entity, null);
            }
        }
    }

    private AuditService getAuditService() {
        if (applicationContext != null) {
            try {
                return applicationContext.getBean(AuditService.class);
            } catch (Exception e) {
                // Service not available during startup
                return null;
            }
        }
        return null;
    }

    private boolean isAuditableEntity(Object entity) {
        // Only audit specific entities to avoid infinite loops
        String entityName = entity.getClass().getSimpleName();
        return !"AuditLog".equals(entityName); // Don't audit the audit log itself
    }

    private Long getEntityId(Object entity) {
        try {
            // Use reflection to get the ID field
            var idField = entity.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            Object idValue = idField.get(entity);
            return idValue instanceof Long ? (Long) idValue : null;
        } catch (Exception e) {
            return null;
        }
    }
}
