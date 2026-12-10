package com.devpulse.devpulse.ingestion.controller;

import com.devpulse.devpulse.ingestion.config.YouTubeProperties;
import com.devpulse.devpulse.ingestion.dto.SyncBatchReportResponse;
import com.devpulse.devpulse.ingestion.service.YouTubeSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/internal/cron")
@RequiredArgsConstructor
public class InternalCronController {

    private final YouTubeSyncService syncService;
    private final YouTubeProperties properties;

    @PostMapping("/youtube-sync")
    public ResponseEntity<?> triggerYouTubeSync(
            @RequestHeader(value = "X-Cron-Secret", required = false) String providedSecret,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        if (!isAuthorized(providedSecret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or missing X-Cron-Secret"));
        }
        SyncBatchReportResponse report = syncService.runAllActiveConfigs(force);
        return ResponseEntity.ok(report);
    }

    @PostMapping("/verify-media")
    public ResponseEntity<?> triggerMediaVerification(
            @RequestHeader(value = "X-Cron-Secret", required = false) String providedSecret,
            @RequestParam(defaultValue = "50") int batchSize
    ) {
        if (!isAuthorized(providedSecret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or missing X-Cron-Secret"));
        }
        return ResponseEntity.ok(syncService.verifyPublishedMedia(batchSize));
    }

    private boolean isAuthorized(String provided) {
        if (provided == null || properties.getCronSecret() == null) return false;
        return MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                properties.getCronSecret().getBytes(StandardCharsets.UTF_8)
        );
    }
}