package com.bai3.aspect;

import com.bai3.exception.OtpValidationException;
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
public class OtpValidationAspect {
    
    private static final String DEFAULT_OTP = "123456";
    private static final String OTP_HEADER = "X-OTP";
    
    @Around("@annotation(com.bai3.annotation.RequireOtp)")
    public Object validateOtp(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("OTP Validation Aspect triggered for method: {}", joinPoint.getSignature().getName());
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new OtpValidationException("Request context not found");
        }
        
        String otp = attributes.getRequest().getHeader(OTP_HEADER);
        log.info("Received OTP from header: {}", otp);
        
        if (otp == null || !otp.equals(DEFAULT_OTP)) {
            log.error("OTP validation failed. Expected: {}, Received: {}", DEFAULT_OTP, otp);
            throw new OtpValidationException("Invalid OTP. Transaction rejected.");
        }
        
        log.info("OTP validation successful");
        return joinPoint.proceed();
    }
}

