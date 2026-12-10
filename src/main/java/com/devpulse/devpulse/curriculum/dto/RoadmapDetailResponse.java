package com.devpulse.devpulse.curriculum.dto;

import java.util.List;

public record RoadmapDetailResponse(
        Long id,
        String slug,
        String title,
        String description,
        String targetRole,
        String difficulty,
        Short estHours,
        int totalTargetVideos,
        List<RoadmapNodeResponse> nodes
) {}