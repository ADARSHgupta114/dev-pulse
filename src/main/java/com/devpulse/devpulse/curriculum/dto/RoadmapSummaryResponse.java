package com.devpulse.devpulse.curriculum.dto;

public record RoadmapSummaryResponse(
        Long id,
        String slug,
        String title,
        String description,
        String targetRole,
        String difficulty,
        Short estHours,
        int nodeCount,
        int totalTargetVideos
) {}