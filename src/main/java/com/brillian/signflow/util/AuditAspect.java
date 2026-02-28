package com.brillian.signflow.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.AuditLogService;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogService auditLogService;

    @AfterReturning(value = "@annotation(audit)", returning = "result")
    public void logAfterSuccess(JoinPoint joinPoint, Audit audit, Object result) {
        processLog(joinPoint, audit, null);
    }

    @AfterThrowing(value = "@annotation(audit)", throwing = "ex")
    public void logAfterError(JoinPoint joinPoint, Audit audit, Exception ex) {
        processLog(joinPoint, audit, ex);
    }

    private void processLog(JoinPoint joinPoint, Audit audit, Exception ex) {

        String action = audit.action();
        String description = audit.description();

        if (ex != null) {
            action = action + "_FAILED";
        }

        String nomorInduk = getCurrentUser();
        String detail = buildDetail(joinPoint, description, ex);

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            auditLogService.log(
                    nomorInduk,
                    action,
                    detail,
                    request.getRemoteAddr(),
                    request.getRequestURI(),
                    request.getMethod()
            );
        } else {
            // Scheduler / Internal task
            auditLogService.log(
                    nomorInduk,
                    action,
                    detail + " (Internal Task)",
                    "127.0.0.1",
                    "INTERNAL/SCHEDULER",
                    "SYSTEM"
            );
        }
    }

    private String buildDetail(JoinPoint joinPoint, String description, Exception ex) {
        String methodName = joinPoint.getSignature().getName();

        if (ex == null) {
            return description.isBlank()
                    ? "Success execute: " + methodName
                    : description;
        } else {
            return "Error in " + methodName + ": " + ex.getMessage();
        }
    }

    private String getCurrentUser() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth == null || !auth.isAuthenticated()
                    || auth instanceof AnonymousAuthenticationToken) {
                return "SYSTEM";
            }

            Object principal = auth.getPrincipal();
            if (principal instanceof UserPrincipal userPrincipal) {
                return userPrincipal.getNomorInduk();
            }

            return "SYSTEM";
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}