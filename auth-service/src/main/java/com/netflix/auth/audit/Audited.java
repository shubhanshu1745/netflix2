package com.netflix.auth.audit;

import com.netflix.auth.entity.AuditLog;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods that should be audited.
 * When applied to a controller method, an audit log entry will be created.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audited {
    
    /**
     * The action being performed (e.g., CREATE, UPDATE, DELETE)
     */
    String action();
    
    /**
     * The type of entity being affected
     */
    AuditLog.EntityType entityType();
    
    /**
     * Description of the action for logging purposes
     */
    String description() default "";
}
