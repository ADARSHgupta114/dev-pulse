package com.devpulse.devpulse.curriculum.dto;

public record SkillResponse(
        Long id,
        Long topicId,
        String topicSlug,
        String topicName,
        String slug,
        String name,
        String category,
        int publishedCardCount
) {}