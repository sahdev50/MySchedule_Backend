package com.spring.myschedule.infrastructure.web;


import com.spring.myschedule.shared.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Purpose: Centralized HTTP exception translation interceptor.
 * Why it exists: Enforces strict API contract uniformity using RFC 7807 Problem Details for all API consumers.
 * How it works: Uses Spring @RestControllerAdvice to wrap Controller execution routes via AOP proxies.
 * SOLID: Single Responsibility Principle (Separates API error mapping from business controllers).
 * Design Pattern: Interceptor / Exception Shielding Pattern.
 * Security Considerations: Masks internal stack traces and SQL anomalies from external clients to prevent reconnaissance.
 * Performance Considerations: Fast mapping path without heavy reflection.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String CORRELATION_ID_KEY = "correlationId";

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        log.warn("Domain rule violation: [{}] - {}", ex.getErrorCode(), ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getHttpStatus(), ex.getMessage());
        problem.setTitle("Business Rule Violation");
        problem.setType(URI.create("https://api.myschedule.enterprise.com/errors/" + ex.getErrorCode()));
        problem.setProperty("errorCode", ex.getErrorCode());
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty(CORRELATION_ID_KEY, MDC.get(CORRELATION_ID_KEY));
        problem.setInstance(URI.create(request.getRequestURI()));

        return ResponseEntity.status(ex.getHttpStatus()).body(problem);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.warn("Payload validation failed for URI: {}", request.getRequestURI());
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Request Payload Validation Failed");
        problem.setType(URI.create("https://api.myschedule.enterprise.com/errors/VALIDATION_FAILED"));
        problem.setDetail("One or more fields failed validation criteria.");

        Map<String, String> invalidFields = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            invalidFields.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        problem.setProperty("invalidFields", invalidFields);
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty(CORRELATION_ID_KEY, MDC.get(CORRELATION_ID_KEY));
        problem.setInstance(URI.create(request.getRequestURI()));

        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public ResponseEntity<ProblemDetail> handleSecurityExceptions(Exception ex, HttpServletRequest request) {
        HttpStatus status = ex instanceof AuthenticationException ? HttpStatus.UNAUTHORIZED : HttpStatus.FORBIDDEN;
        log.warn("Security boundary intercept: {} at {}", ex.getMessage(), request.getRequestURI());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setTitle(status == HttpStatus.UNAUTHORIZED ? "Authentication Required" : "Access Denied");
        problem.setType(URI.create("https://api.myschedule.enterprise.com/errors/SECURITY_VIOLATION"));
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty(CORRELATION_ID_KEY, MDC.get(CORRELATION_ID_KEY));
        problem.setInstance(URI.create(request.getRequestURI()));

        return ResponseEntity.status(status).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnhandledException(Exception ex, HttpServletRequest request) {
        log.error("CRITICAL: Unhandled system fault detected at URI: {}", request.getRequestURI(), ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An internal system error occurred.");
        problem.setTitle("Internal Server Error");
        problem.setType(URI.create("https://api.myschedule.enterprise.com/errors/INTERNAL_FAULT"));
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty(CORRELATION_ID_KEY, MDC.get(CORRELATION_ID_KEY));
        problem.setInstance(URI.create(request.getRequestURI()));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }
}
