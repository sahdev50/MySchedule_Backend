package com.spring.myschedule.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Purpose: Base abstract exception for all unrecoverable domain and business rule violations.
 * Why it exists: Provides a uniform structure containing HTTP mapping states and distinct domain error codes.
 * How it works: Extends RuntimeException to act as an unchecked interrupt, caught globally by the Web layer.
 * SOLID: Open/Closed Principle (Open for extension by specific domain failures, closed for modification).
 * Design Pattern: Layer Supertype (Exception Domain).
 * Complexity: Time O(1), Space O(1).
 */
@Getter
public abstract class BusinessException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;

    protected BusinessException(String message, String errorCode, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    protected BusinessException(String message, Throwable cause, String errorCode, HttpStatus httpStatus) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}
