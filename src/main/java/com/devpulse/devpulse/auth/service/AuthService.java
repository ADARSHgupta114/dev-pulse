package com.devpulse.devpulse.auth.service;

import com.devpulse.devpulse.auth.dto.request.RegisterRequest;
import com.devpulse.devpulse.auth.dto.response.UserSummaryResponse;

public interface AuthService {
    UserSummaryResponse register(RegisterRequest request);
}