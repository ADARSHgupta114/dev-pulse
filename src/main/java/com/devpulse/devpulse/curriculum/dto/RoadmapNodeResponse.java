package com.devpulse.devpulse.curriculum.dto;

public record RoadmapNodeResponse(
        Long id,
        Long parentNodeId,
        short nodeOrder,
        String title,
        String description,
        String difficulty,
        short targetVideoCount,
        Long topicId,
        String topicSlug,
        String topicName,
        Long skillId,
        String skillSlug,
        String skillName
) {}