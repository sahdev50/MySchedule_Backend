package com.spring.myschedule.modules.identity.domain;


import com.spring.myschedule.shared.domain.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Purpose: Represents a database-backed security authority mapping.
 * Why it exists: Integrates our RoleName enum safely with relational persistence.
 * Design Pattern: Layer Supertype subclassing.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseAuditableEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "name", length = 50, nullable = false, unique = true)
    private RoleName name;

    @Column(name = "description")
    private String description;
}