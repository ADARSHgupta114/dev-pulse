package com.devpulse.devpulse.auth.dto.request;

public record RegisterRequest(
        String email,
        String password,
        String displayName,
        String timezone,
        String deviceId,
        String deviceName
) {}