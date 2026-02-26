package com.brillian.signflow.util;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.AuditLogService;

@Aspect
@Component
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final HttpServletRequest request;

    public AuditAspect(AuditLogService auditLogService,
                       HttpServletRequest request) {
        this.auditLogService = auditLogService;
        this.request = request;
    }

    @AfterReturning("@annotation(org.springframework.transaction.annotation.Transactional)")
    public void logAfterSuccess(JoinPoint joinPoint) {

        String methodName = joinPoint.getSignature().getName();
        String action = extractAction(methodName);

        String nomorInduk = getCurrentUser();

        auditLogService.log(
                nomorInduk,
                action,
                "Success execute: " + methodName,
                request.getRemoteAddr(),
                request.getRequestURI(),
                request.getMethod()
        );
    }

    @AfterThrowing(
        value = "@annotation(org.springframework.transaction.annotation.Transactional)",
        throwing = "ex"
    )
    public void logAfterError(JoinPoint joinPoint, Exception ex) {

        String methodName = joinPoint.getSignature().getName();
        String action = extractAction(methodName);

        String nomorInduk = getCurrentUser();

        auditLogService.log(
                nomorInduk,
                action + "_FAILED",
                "Error: " + ex.getMessage(),
                request.getRemoteAddr(),
                request.getRequestURI(),
                request.getMethod()
        );
    }

    private String extractAction(String methodName) {
        return methodName.toUpperCase();
    }

    private String getCurrentUser() {
        try {
            var auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext()
                    .getAuthentication();

            if (auth == null || !auth.isAuthenticated() ||
                auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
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
