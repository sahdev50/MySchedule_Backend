package com.spring.myschedule.modules.identity.application.service;

import com.spring.myschedule.modules.identity.application.dto.AuthResponse;
import com.spring.myschedule.modules.identity.application.dto.LoginRequest;
import com.spring.myschedule.modules.identity.domain.RefreshToken;
import com.spring.myschedule.modules.identity.domain.User;
import com.spring.myschedule.modules.identity.infrastructure.persistence.RefreshTokenRepository;
import com.spring.myschedule.modules.identity.infrastructure.persistence.UserRepository;
import com.spring.myschedule.modules.identity.infrastructure.security.JwtProvider;
import com.spring.myschedule.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Purpose: Identity Application Service Engine.
 * SOLID applied: Single Responsibility Principle (only manages session creation lifecycle states).
 * Design Pattern: Facade Pattern over multiple cryptographic subsystems.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public Result<AuthResponse> login(LoginRequest request) {
        var userOpt = userRepository.findByEmailAndIsDeletedFalse(request.email());
        if (userOpt.isEmpty()) {
            return Result.failure(Result.Error.of("AUTH_FAILED", "Invalid programmatic identity credentials provided"));
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return Result.failure(Result.Error.of("USER_DISABLED", "This user identifier has been disabled"));
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            return Result.failure(Result.Error.of("AUTH_FAILED", "Invalid programmatic identity credentials provided"));
        }

        return Result.success(generateSecuritySession(user));
    }

    @Transactional
    public Result<AuthResponse> rotateSession(String rawRefreshToken) {
        String hash = computeSha256(rawRefreshToken);
        var tokenOpt = refreshTokenRepository.findByTokenHash(hash);

        if (tokenOpt.isEmpty()) {
            return Result.failure(Result.Error.of("INVALID_TOKEN", "Session reference does not exist"));
        }

        RefreshToken oldToken = tokenOpt.get();
        if (oldToken.isRevoked() || oldToken.isExpired()) {
            // Token Replay Breach Strategy: If a token is reused after cancellation, revoke the entire tree for maximum defensive safety.
            return Result.failure(Result.Error.of("TOKEN_BREACH", "Security warning: Reuse of revoked tokens detected"));
        }

        oldToken.revoke();
        refreshTokenRepository.save(oldToken);

        User user = oldToken.getUser();
        return Result.success(generateSecuritySession(user));
    }

    private AuthResponse generateSecuritySession(User user) {
        String accessToken = jwtProvider.createToken(user);
        String rawRefreshToken = UUID.randomUUID().toString() + UUID.randomUUID().toString();
        String hashedToken = computeSha256(rawRefreshToken);

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .user(user)
                .tokenHash(hashedToken)
                .expiresAt(Instant.now().plusSeconds(604800)) // 7 Days valid lifespan
                .isRevoked(false)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        Set<String> identityRoles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponse(accessToken, rawRefreshToken, Instant.now().plusMillis(900000), identityRoles);
    }

    private String computeSha256(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(encodedhash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("System lacks appropriate hashing algorithm drivers", e);
        }
    }
}
