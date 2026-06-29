package com.spring.myschedule.modules.identity.domain;

/**
 * Purpose: Strongly-typed mapping of system roles.
 * Why it exists: Enforces compile-time structural validation for security checks.
 * SOLID applied: Single Responsibility Principle (only owns role classification definitions).
 */
public enum RoleName {
    SUPER_ADMIN,
    OWNER,
    REGIONAL_MANAGER,
    STORE_MANAGER,
    SHIFT_MANAGER,
    SUPERVISOR,
    EMPLOYEE,
    GUEST
}
