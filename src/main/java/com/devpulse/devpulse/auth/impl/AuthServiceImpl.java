package com.devpulse.devpulse.auth.impl;

import com.devpulse.devpulse.auth.dto.request.LoginRequest;
import com.devpulse.devpulse.auth.dto.request.RegisterRequest;
import com.devpulse.devpulse.auth.dto.response.AuthResponse;
import com.devpulse.devpulse.auth.dto.response.UserSummaryResponse;
import com.devpulse.devpulse.auth.entity.RefreshToken;
import com.devpulse.devpulse.auth.entity.User;
import com.devpulse.devpulse.auth.repository.RefreshTokenRepository;
import com.devpulse.devpulse.auth.repository.UserRepository;
import com.devpulse.devpulse.auth.security.JwtTokenProvider;
import com.devpulse.devpulse.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.refresh-expiration-days}")
    private long refreshExpirationDays;

    @Override
    @Transactional
    public UserSummaryResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName())
                .timezone(request.timezone() != null ? request.timezone() : "UTC")
                .build();

        return toSummary(userRepository.save(user));
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        User user = userRepository.findByEmailIgnoreCaseAndDeletedAtIsNull(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String rawRefreshToken = UUID.randomUUID().toString() + "." + UUID.randomUUID();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(sha256Hex(rawRefreshToken))
                .familyId(UUID.randomUUID())
                .deviceId(request.deviceId())
                .deviceName(request.deviceName())
                .expiresAt(OffsetDateTime.now().plusDays(refreshExpirationDays))
                .build();

        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtTokenProvider.getAccessExpirationSeconds(),
                toSummary(user)
        );
    }

    @Override
    @Transactional
    public UserSummaryResponse updateUser(UUID userId, RegisterRequest request) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (request.email() != null && !request.email().isBlank()) {
            String normalizedEmail = request.email().trim().toLowerCase();
            if (!normalizedEmail.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull(normalizedEmail)) {
                throw new IllegalArgumentException("Email is already registered");
            }
            user.setEmail(normalizedEmail);
        }

        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        if (request.displayName() != null) {
            user.setDisplayName(request.displayName().trim());
        }

        if (request.timezone() != null) {
            user.setTimezone(request.timezone().trim());
        }

        return toSummary(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setDeletedAt(OffsetDateTime.now());
        user.setAccountStatus("DELETED");
        userRepository.save(user);
    }

    private UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.isGuest(),
                user.isEmailVerified(),
                user.getRole(),
                user.getAccountStatus(),
                user.getTimezone()
        );
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
