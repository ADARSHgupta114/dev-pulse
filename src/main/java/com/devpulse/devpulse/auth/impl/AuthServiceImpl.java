package com.devpulse.devpulse.auth.impl;

import com.devpulse.devpulse.auth.dto.request.RegisterRequest;
import com.devpulse.devpulse.auth.dto.response.UserSummaryResponse;
import com.devpulse.devpulse.auth.entity.User;
import com.devpulse.devpulse.auth.repository.UserRepository;
import com.devpulse.devpulse.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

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

        User saved = userRepository.save(user);

        return new UserSummaryResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getDisplayName(),
                saved.getAvatarUrl(),
                saved.isGuest(),
                saved.isEmailVerified(),
                saved.getRole(),
                saved.getAccountStatus(),
                saved.getTimezone()
        );
    }
}