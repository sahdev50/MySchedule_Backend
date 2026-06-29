package com.spring.myschedule.shared.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Purpose: Abstract base class for all JPA persistence entities requiring immutable identity and audit tracking.
 * Why it exists: Enforces DRY across the domain model, ensuring consistency in auditing, concurrency locking, and deletions.
 * How it works: Leverages Spring Data JPA Auditing via entity listeners to intercept lifecycle hooks.
 * Annotations Breakdown:
 * - @MappedSuperclass: Tells Hibernate not to create a table for this class, but to merge its fields into subclasses.
 * - @EntityListeners: Hooks Spring's AuditingEntityListener to auto-populate created/modified fields.
 * - @Id & @GeneratedValue: Defines the primary key using random UUID (v4) generation at the application boundary.
 * - @Version: Automatically manages concurrency. Hibernate increments this; throws OptimisticLockException on mismatch.
 * SOLID: Liskov Substitution Principle (Subclasses safely inherit structural contract).
 * Design Pattern: Layer Supertype.
 * Complexity: Time O(1), Space O(1).
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseAuditableEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    /**
     * Executes a soft delete operation.
     */
    public void softDelete() {
        this.isDeleted = true;
    }
}