package com.netflix.auth.audit;

import com.netflix.auth.entity.AuditLog;
import com.netflix.auth.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Aspect for automatic audit logging of annotated methods.
 * Captures admin ID from JWT token, action details, and request metadata.
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogService auditLogService;

    @Around("@annotation(audited)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
        // Get request details
        HttpServletRequest request = getCurrentRequest();
        String adminId = extractAdminId(request);
        String adminEmail = extractAdminEmail(request);
        String ipAddress = extractIpAddress(request);
        String userAgent = request != null ? request.getHeader("User-Agent") : null;
        
        // Get method details
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getName();
        Object[] args = joinPoint.getArgs();
        String[] paramNames = signature.getParameterNames();
        
        // Build details map
        Map<String, Object> details = new HashMap<>();
        details.put("method", methodName);
        details.put("description", audited.description());
        
        // Add path variables and request params
        for (int i = 0; i < paramNames.length && i < args.length; i++) {
            if (args[i] != null && isSimpleType(args[i])) {
                details.put(paramNames[i], args[i].toString());
            }
        }
        
        // Extract entity ID from arguments if present
        String entityId = extractEntityId(paramNames, args);
        
        Object result = null;
        Exception exception = null;
        
        try {
            result = joinPoint.proceed();
            details.put("status", "SUCCESS");
        } catch (Exception e) {
            exception = e;
            details.put("status", "FAILED");
            details.put("error", e.getMessage());
        }
        
        // Log the action asynchronously
        auditLogService.logAsync(
                adminId,
                adminEmail,
                audited.action(),
                audited.entityType(),
                entityId,
                details,
                ipAddress,
                userAgent
        );
        
        if (exception != null) {
            throw exception;
        }
        
        return result;
    }


    private HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String extractAdminId(HttpServletRequest request) {
        if (request == null) return "unknown";
        // Admin ID is typically set by the auth filter from JWT
        String adminId = request.getHeader("X-Admin-Id");
        return adminId != null ? adminId : "unknown";
    }

    private String extractAdminEmail(HttpServletRequest request) {
        if (request == null) return "unknown";
        String adminEmail = request.getHeader("X-Admin-Email");
        return adminEmail != null ? adminEmail : "unknown";
    }

    private String extractIpAddress(HttpServletRequest request) {
        if (request == null) return "unknown";
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String extractEntityId(String[] paramNames, Object[] args) {
        for (int i = 0; i < paramNames.length && i < args.length; i++) {
            String name = paramNames[i].toLowerCase();
            if (name.equals("id") || name.endsWith("id") || name.equals("videoid") || name.equals("userid")) {
                if (args[i] != null) {
                    return args[i].toString();
                }
            }
        }
        return null;
    }

    private boolean isSimpleType(Object obj) {
        return obj instanceof String || 
               obj instanceof Number || 
               obj instanceof Boolean ||
               obj instanceof Enum;
    }
}
