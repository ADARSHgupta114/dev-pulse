package com.devpulse.devpulse.feed.dto;

import java.util.List;

public record FeedPageResponse(
        List<FeedCardResponse> items,
        String nextCursor,
        boolean hasMore,
        FeedMeta meta
) {
    public record FeedMeta(
            Long topicId,
            Long skillId,
            String lang,
            String difficulty,
            int count
    ) {}
}