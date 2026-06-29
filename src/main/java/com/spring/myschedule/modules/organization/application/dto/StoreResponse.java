package com.spring.myschedule.modules.organization.application.dto;

import java.util.UUID;

public record StoreResponse(
        UUID id,
        String name,
        String code,
        String timezone
) {}