package com.spring.myschedule.shared.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Purpose: Represents an immutable fact that has occurred within the domain.
 * Why it exists: Decouples aggregate operations from side effects (e.g., sending emails after schedule publish).
 * How it works: Published via Spring's ApplicationEventPublisher and consumed asynchronously by listeners.
 * SOLID: Dependency Inversion Principle / Interface Segregation Principle.
 * Design Pattern: Observer Pattern.
 * Complexity: Time O(1), Space O(1).
 */
public interface DomainEvent {
    UUID eventId();
    Instant occurredOn();
}