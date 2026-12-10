package com.devpulse.devpulse.curriculum.dto;

public record TopicResponse(
        Long id,
        String slug,
        String name,
        String description,
        String iconName,
        String accentColor,
        short displayOrder,
        int publishedCardCount
) {}