package com.spring.myschedule.modules.organization.domain;

import com.spring.myschedule.shared.domain.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.ZoneId;
import java.util.TimeZone;

@Entity
@Table(name = "stores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Store extends BaseAuditableEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "timezone", nullable = false, length = 50)
    @Builder.Default
    private String timezone = "UTC";

    public void updateTimezone(String newTimezone) {
        if (!ZoneId.getAvailableZoneIds().contains(newTimezone)) {
            throw new IllegalArgumentException("Invalid Timezone identifier");
        }
        this.timezone = newTimezone;
    }
}