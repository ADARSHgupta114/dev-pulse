package com.devpulse.devpulse.auth.impl;

import com.devpulse.devpulse.auth.dto.request.RegisterRequest;
import com.devpulse.devpulse.auth.dto.response.UserSummaryResponse;
import com.devpulse.devpulse.auth.entity.User;
import com.devpulse.devpulse.auth.repository.UserRepository;
import com.devpulse.devpulse.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserSummaryResponse register(@NonNull RegisterRequest request) {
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
    public UserSummaryResponse updateUser(UUID userId, @NonNull RegisterRequest request) {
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
    public void deleteUser(UUID userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setDeletedAt(OffsetDateTime.now());
        user.setAccountStatus("DELETED");
        userRepository.save(user);
    }

    private UserSummaryResponse toSummary(@NonNull User user) {
        return new UserSummaryResponse(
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
}