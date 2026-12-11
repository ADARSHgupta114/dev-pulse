package com.devpulse.devpulse.auth.controller;

import com.devpulse.devpulse.auth.dto.request.RegisterRequest;
import com.devpulse.devpulse.auth.dto.response.UserSummaryResponse;
import com.devpulse.devpulse.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserSummaryResponse> register(@RequestBody RegisterRequest request) {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }
    @PatchMapping("/users/{id}")
    public ResponseEntity<UserSummaryResponse> updateUser(
            @PathVariable UUID id,
            @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.ok(authService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        authService.deleteUser(id);
            return ResponseEntity.noContent().build();
    }
}