package com.devpulse.devpulse.ingestion.client;

import com.devpulse.devpulse.ingestion.config.YouTubeProperties;
import com.devpulse.devpulse.ingestion.dto.YouTubeApiModels.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class YouTubeApiClient {

    private final RestClient youtubeRestClient;
    private final YouTubeProperties properties;

    public record SearchBatch(List<String> videoIds, String nextPageToken) {}

    /** Costs 100 quota units */
    public SearchBatch searchVideos(
            String query,
            String languageCode,
            String videoDurationType,
            String pageToken,
            int maxResults
    ) {
        String apiDuration = switch (videoDurationType == null ? "ANY" : videoDurationType.toUpperCase()) {
            case "SHORT" -> "short";
            case "MEDIUM" -> "medium";
            case "LONG" -> "long";
            default -> null;
        };

        SearchResponse response = youtubeRestClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/search")
                            .queryParam("part", "id")
                            .queryParam("type", "video")
                            .queryParam("videoEmbeddable", "true")
                            .queryParam("safeSearch", "strict")
                            .queryParam("q", query)
                            .queryParam("relevanceLanguage", languageCode.toLowerCase())
                            .queryParam("maxResults", Math.min(maxResults, 25))
                            .queryParam("key", properties.getApiKey());

                    if (apiDuration != null) {
                        builder.queryParam("videoDuration", apiDuration);
                    }
                    if (pageToken != null && !pageToken.isBlank()) {
                        builder.queryParam("pageToken", pageToken);
                    }
                    return builder.build();
                })
                .retrieve()
                .body(SearchResponse.class);

        if (response == null || response.items() == null) {
            return new SearchBatch(List.of(), null);
        }

        List<String> ids = response.items().stream()
                .map(SearchItem::id)
                .filter(Objects::nonNull)
                .map(SearchId::videoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return new SearchBatch(ids, response.nextPageToken());
    }

    /** Costs 1 quota unit for up to 50 video IDs */
    public List<VideoItem> fetchVideoDetails(List<String> videoIds) {
        if (videoIds == null || videoIds.isEmpty()) {
            return List.of();
        }

        String joinedIds = String.join(",", videoIds.subList(0, Math.min(videoIds.size(), 50)));
        VideosListResponse response = youtubeRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/videos")
                        .queryParam("part", "snippet,contentDetails,status,statistics")
                        .queryParam("id", joinedIds)
                        .queryParam("key", properties.getApiKey())
                        .build())
                .retrieve()
                .body(VideosListResponse.class);

        return (response != null && response.items() != null) ? response.items() : List.of();
    }
}