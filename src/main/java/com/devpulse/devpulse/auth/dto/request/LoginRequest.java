package com.devpulse.devpulse.auth.dto.request;

public record LoginRequest(
        String email,
        String password,
        String deviceId,
        String deviceName
) {}
