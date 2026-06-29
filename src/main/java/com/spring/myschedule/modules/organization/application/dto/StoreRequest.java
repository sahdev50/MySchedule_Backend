package com.spring.myschedule.modules.organization.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StoreRequest(
        @NotBlank(message = "Store name is required")
        @Size(max = 150, message = "Store name cannot exceed 150 characters")
        String name,

        @NotBlank(message = "Store code is required")
        @Size(max = 50, message = "Store code cannot exceed 50 characters")
        String code,

        @NotBlank(message = "Timezone is required")
        String timezone
) {}