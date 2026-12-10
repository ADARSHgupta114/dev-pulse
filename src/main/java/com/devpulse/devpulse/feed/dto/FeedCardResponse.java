package com.devpulse.devpulse.feed.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FeedCardResponse(
        UUID id,
        String slug,
        String title,
        String summary,
        String cardType,
        String difficulty,
        String languageCode,
        Short durationSecs,
        Short xpReward,
        String externalVideoId,
        String embedUrl,
        Integer startSecs,
        Integer endSecs,
        String thumbnailUrl,
        String channelTitle,
        List<String> tags,
        TopicBadge topic,
        List<SkillBadge> skills,
        CardStats stats,
        Instant publishedAt
) {
    public record TopicBadge(Long id, String slug, String name) {}
    public record SkillBadge(Long id, String slug, String name) {}
    public record CardStats(
            Integer viewCount,
            Integer likeCount,
            Integer bookmarkCount,
            Long ytViewCount,
            Long ytLikeCount,
            BigDecimal qualityScore
    ) {}
}