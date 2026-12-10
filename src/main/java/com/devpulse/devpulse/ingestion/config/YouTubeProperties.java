package com.devpulse.devpulse.ingestion.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "youtube")
public class YouTubeProperties {
    private String apiKey = "AIzaSyDDnrZR-5D2B-DIggIyCDHFnQAiO1PsS1o";
    private String baseUrl = "https://www.googleapis.com/youtube/v3";
    private int dailyQuotaLimit = 8000;
    private String cronSecret = "devpulse-local-cron-secret";
}