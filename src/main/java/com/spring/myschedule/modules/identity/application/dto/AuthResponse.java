package com.spring.myschedule.modules.identity.application.dto;

import java.time.Instant;
import java.util.Set;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        Instant expiresAt,
        Set<String> roles
) {}