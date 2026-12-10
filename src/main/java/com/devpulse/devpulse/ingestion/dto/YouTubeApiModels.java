package com.devpulse.devpulse.ingestion.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class YouTubeApiModels {

    private YouTubeApiModels() {}

    public record SearchResponse(String nextPageToken, List<SearchItem> items) {}
    public record SearchItem(SearchId id) {}
    public record SearchId(String videoId) {}

    public record VideosListResponse(List<VideoItem> items) {}
    public record VideoItem(
            String id,
            VideoSnippet snippet,
            VideoContentDetails contentDetails,
            VideoStatus status,
            VideoStatistics statistics
    ) {}

    public record VideoSnippet(
            String channelId,
            String channelTitle,
            String title,
            String description,
            Instant publishedAt,
            List<String> tags,
            String defaultLanguage,
            String defaultAudioLanguage,
            Map<String, Thumbnail> thumbnails
    ) {}

    public record Thumbnail(String url, Integer width, Integer height) {}
    public record VideoContentDetails(String duration) {}
    public record VideoStatus(String privacyStatus, Boolean embeddable) {}
    public record VideoStatistics(String viewCount, String likeCount) {}
}