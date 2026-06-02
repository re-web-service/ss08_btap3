package com.bai3.aspect;

import com.bai3.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
public class ManagerApprovalAspect {

    private static final String REQUIRED_ROLE = "MANAGER";
    private static final String ROLE_HEADER = "X-Role";

    @Around("@annotation(com.bai3.annotation.RequireManagerApproval)")
    public Object validateManagerApproval(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("Manager Approval Aspect triggered for method: {}", joinPoint.getSignature().getName());

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new UnauthorizedException("Request context not found");
        }

        String role = attributes.getRequest().getHeader(ROLE_HEADER);
        log.info("Received Role from header: {}", role);

        if (role == null || !role.equals(REQUIRED_ROLE)) {
            log.error("Manager approval failed. Expected: {}, Received: {}", REQUIRED_ROLE, role);
            throw new UnauthorizedException("Only MANAGER can approve refunds. Access denied.");
        }

        log.info("Manager approval successful");
        return joinPoint.proceed();
    }
}

