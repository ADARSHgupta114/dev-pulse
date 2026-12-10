package com.devpulse.devpulse.auth.dto.response;

import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String email,
        String displayName,
        String avatarUrl,
        boolean isGuest,
        boolean emailVerified,
        String role,
        String accountStatus,
        String timezone
) {}