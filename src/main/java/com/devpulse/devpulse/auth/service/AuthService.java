package com.devpulse.devpulse.auth.service;

import com.devpulse.devpulse.auth.dto.request.LoginRequest;
import com.devpulse.devpulse.auth.dto.request.RegisterRequest;
import com.devpulse.devpulse.auth.dto.response.AuthResponse;
import com.devpulse.devpulse.auth.dto.response.UserSummaryResponse;

import java.util.UUID;

public interface AuthService {
    UserSummaryResponse register(RegisterRequest request);
    UserSummaryResponse updateUser(UUID userId, RegisterRequest request);
    void deleteUser(UUID userId);
    AuthResponse login(LoginRequest request);

}