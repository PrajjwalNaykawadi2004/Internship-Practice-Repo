package com.student.StudentManagementAPI.interceptor;

import com.student.StudentManagementAPI.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class BidAuditInterceptor implements HandlerInterceptor {

    private static final Logger logger =

            LoggerFactory.getLogger(BidAuditInterceptor.class);

    private final AuditLogService auditLogService;

    public BidAuditInterceptor(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception) {

        if (response.getStatus() < 200 || response.getStatus() >= 300
                || exception != null) {
            return;
        }

        String action;

        if (HttpMethod.GET.matches(request.getMethod())) {
            action = "VIEW_BIDS";
        } else if (HttpMethod.POST.matches(request.getMethod())) {
            action = "SUBMIT_BID";
        } else {
            return;
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return;
        }

        try {
            auditLogService.log(
                    authentication.getName(),
                    action,
                    "SEALED_BID",
                    (Long) request.getAttribute("auditEntityId"),
                    "Successful " + action + " request to " + request.getRequestURI(),
                    request
            );
        } catch (Exception e) {
            logger.error("Failed to save bid audit log", e);
        }
    }
}