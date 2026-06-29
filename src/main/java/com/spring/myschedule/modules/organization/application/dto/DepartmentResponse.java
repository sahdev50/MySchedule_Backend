package com.spring.myschedule.modules.organization.application.dto;

import java.util.UUID;

public record DepartmentResponse(
        UUID id,
        UUID storeId,
        String name
) {}