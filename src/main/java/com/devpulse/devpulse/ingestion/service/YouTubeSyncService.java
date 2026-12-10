package com.devpulse.devpulse.ingestion.service;

import com.devpulse.devpulse.feed.entity.Card;
import com.devpulse.devpulse.feed.entity.CardSkill;
import com.devpulse.devpulse.feed.repository.CardRepository;
import com.devpulse.devpulse.feed.repository.CardSkillRepository;
import com.devpulse.devpulse.ingestion.client.YouTubeApiClient;
import com.devpulse.devpulse.ingestion.client.YouTubeApiClient.SearchBatch;
import com.devpulse.devpulse.ingestion.config.YouTubeProperties;
import com.devpulse.devpulse.ingestion.dto.SyncBatchReportResponse;
import com.devpulse.devpulse.ingestion.dto.YouTubeApiModels.Thumbnail;
import com.devpulse.devpulse.ingestion.dto.YouTubeApiModels.VideoContentDetails;
import com.devpulse.devpulse.ingestion.dto.YouTubeApiModels.VideoItem;
import com.devpulse.devpulse.ingestion.dto.YouTubeApiModels.VideoSnippet;
import com.devpulse.devpulse.ingestion.entity.YouTubeChannel;
import com.devpulse.devpulse.ingestion.entity.YouTubeSyncConfig;
import com.devpulse.devpulse.ingestion.entity.YouTubeSyncRun;
import com.devpulse.devpulse.ingestion.repository.YouTubeChannelRepository;
import com.devpulse.devpulse.ingestion.repository.YouTubeSyncConfigRepository;
import com.devpulse.devpulse.ingestion.repository.YouTubeSyncRunRepository;
import com.devpulse.devpulse.ingestion.service.ChapterClipExtractor.ClipSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class YouTubeSyncService {

    private static final String MEDIA_SOURCE_YT_SHORT = "YOUTUBE_SHORT";

    private final YouTubeApiClient apiClient;
    private final YouTubeProperties properties;
    private final YouTubeChannelRepository channelRepository;
    private final YouTubeSyncConfigRepository configRepository;
    private final YouTubeSyncRunRepository runRepository;
    private final CardRepository cardRepository;
    private final CardSkillRepository cardSkillRepository;
    private final ChapterClipExtractor clipExtractor;
    private final TransactionTemplate transactionTemplate;

    public SyncBatchReportResponse runAllActiveConfigs(boolean force) {
        List<String> notes = new ArrayList<>();
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            notes.add("YOUTUBE_API_KEY is not configured; skipped live API calls.");
            return new SyncBatchReportResponse(0, 0, 0, 0, 0, properties.getDailyQuotaLimit(), notes);
        }

        Instant now = Instant.now();
        Instant startOfUtcDay = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
        int usedToday = runRepository.sumQuotaUsedSince(startOfUtcDay);
        int limit = properties.getDailyQuotaLimit();

        if (usedToday >= limit) {
            notes.add("Daily YouTube quota guard reached (" + usedToday + "/" + limit + ").");
            return new SyncBatchReportResponse(0, 0, 0, 0, usedToday, limit, notes);
        }

        Map<String, YouTubeChannel> channelsByExternalId = channelRepository.findAllByIsActiveTrue()
                .stream()
                .collect(Collectors.toMap(YouTubeChannel::getChannelId, Function.identity(), (a, b) -> a));

        List<YouTubeSyncConfig> configs = configRepository.findAllActiveWithAssociations();
        int configsProcessed = 0;
        int totalInserted = 0;
        int totalSkipped = 0;
        int quotaThisRun = 0;

        for (YouTubeSyncConfig cfg : configs) {
            if (!force && cfg.getLastSyncedAt() != null) {
                Instant nextAllowed = cfg.getLastSyncedAt().plus(cfg.getSyncIntervalHours(), ChronoUnit.HOURS);
                if (now.isBefore(nextAllowed)) {
                    notes.add("Config #" + cfg.getId() + " skipped (interval cooldown active).");
                    continue;
                }
            }

            if (usedToday + quotaThisRun + 101 > limit) {
                notes.add("Stopped before config #" + cfg.getId() + " to stay under daily quota limit.");
                break;
            }

            Instant runStartedAt = Instant.now();
            int runQuota = 0;

            try {
                // Keep external YouTube HTTP calls outside the DB transaction
                SearchBatch batch = apiClient.searchVideos(
                        cfg.getSearchQuery(),
                        cfg.getLanguageCode(),
                        cfg.getVideoDurationType(),
                        cfg.getNextPageToken(),
                        cfg.getTargetVideoCount()
                );
                runQuota += 100;

                List<VideoItem> videos = apiClient.fetchVideoDetails(batch.videoIds());
                if (!batch.videoIds().isEmpty()) {
                    runQuota += 1;
                }

                final int finalRunQuota = runQuota;
                int[] counts = transactionTemplate.execute(status ->
                        persistConfigBatch(cfg.getId(), batch, videos, channelsByExternalId, runStartedAt, finalRunQuota)
                );

                int inserted = counts != null ? counts[0] : 0;
                int skipped = counts != null ? counts[1] : 0;

                configsProcessed++;
                totalInserted += inserted;
                totalSkipped += skipped;
                quotaThisRun += runQuota;
                notes.add("Config #" + cfg.getId() + " (" + cfg.getSearchQuery() + "): +" + inserted + " cards (" + skipped + " skipped)");

            } catch (Exception ex) {
                log.error("Sync failed for config #{}", cfg.getId(), ex);
                final int failedQuota = runQuota;
                transactionTemplate.executeWithoutResult(status -> {
                    YouTubeSyncRun failedRun = new YouTubeSyncRun();
                    failedRun.setSyncConfig(configRepository.getReferenceById(cfg.getId()));
                    failedRun.setStatus("FAILED");
                    failedRun.setQuotaUnitsUsed(failedQuota);
                    failedRun.setErrorMessage(ex.getMessage());
                    failedRun.setStartedAt(runStartedAt);
                    failedRun.setFinishedAt(Instant.now());
                    runRepository.save(failedRun);
                });
                quotaThisRun += runQuota;
                notes.add("Config #" + cfg.getId() + " FAILED: " + ex.getMessage());
            }
        }

        if (totalInserted > 0) {
            transactionTemplate.executeWithoutResult(status -> {
                cardRepository.refreshTopicPublishedCounts();
                cardRepository.refreshSkillPublishedCounts();
            });
        }

        return new SyncBatchReportResponse(
                configsProcessed,
                totalInserted,
                totalSkipped,
                quotaThisRun,
                usedToday + quotaThisRun,
                limit,
                notes
        );
    }

    private int[] persistConfigBatch(
            Long configId,
            SearchBatch batch,
            List<VideoItem> videos,
            Map<String, YouTubeChannel> channelsByExternalId,
            Instant runStartedAt,
            int runQuota
    ) {
        YouTubeSyncConfig managedCfg = configRepository.findById(configId).orElseThrow();
        Set<String> seenSlugs = new HashSet<>();
        int inserted = 0;
        int skipped = 0;

        for (VideoItem video : videos) {
            if (!isPublicAndEmbeddable(video)) {
                skipped++;
                continue;
            }

            int durationSecs = parseIsoDurationSecs(video.contentDetails());
            String title = video.snippet() != null ? video.snippet().title() : "Untitled";
            String desc = video.snippet() != null ? video.snippet().description() : "";

            List<ClipSegment> segments = clipExtractor.extractSegments(title, desc, durationSecs);
            if (segments.isEmpty()) {
                skipped++;
                continue;
            }

            YouTubeChannel matchedChannel = (video.snippet() != null && video.snippet().channelId() != null)
                    ? channelsByExternalId.get(video.snippet().channelId())
                    : null;
            YouTubeChannel managedChannel = matchedChannel != null
                    ? channelRepository.getReferenceById(matchedChannel.getId())
                    : null;

            String resolvedLang = resolveLanguage(video.snippet(), matchedChannel, managedCfg.getLanguageCode());
            long ytViews = Math.max(0L, parseLongSafe(video.statistics() != null ? video.statistics().viewCount() : null));
            long ytLikes = Math.max(0L, parseLongSafe(video.statistics() != null ? video.statistics().likeCount() : null));
            BigDecimal qualityScore = computeQualityScore(ytViews, ytLikes, matchedChannel);
            String thumbUrl = resolveBestThumbnail(video.snippet());
            String[] tags = extractTags(video.snippet());

            for (ClipSegment seg : segments) {
                String slug = seg.chapterClip()
                        ? "yt-" + video.id() + "-" + seg.startSecs() + "-" + seg.endSecs()
                        : "yt-" + video.id();

                if (!seenSlugs.add(slug) || cardRepository.existsBySlug(slug)) {
                    skipped++;
                    continue;
                }

                Map<String, Object> contentJson = new LinkedHashMap<>();
                contentJson.put("externalVideoId", video.id());
                contentJson.put("channelTitle", video.snippet() != null ? video.snippet().channelTitle() : "");
                contentJson.put("clipKind", seg.chapterClip() ? "CHAPTER_CLIP" : "NATIVE_SHORT");
                contentJson.put("startSecs", seg.startSecs());
                contentJson.put("endSecs", seg.endSecs());
                contentJson.put(
                        "embedUrl",
                        "https://www.youtube.com/embed/" + video.id() + "?start=" + seg.startSecs() + "&end=" + seg.endSecs()
                );

                short clampedReadSecs = (short) Math.max(5, Math.min(seg.durationSecs(), 600));

                Card card = new Card();
                card.setTopic(managedCfg.getTopic());
                card.setSlug(slug);
                card.setTitle(seg.title());
                card.setSummary(truncateSummary(desc));
                card.setCardType(seg.cardType());
                card.setDifficulty(managedCfg.getDifficulty());
                card.setEstReadSecs(clampedReadSecs);
                card.setXpReward(resolveXpReward(managedCfg.getDifficulty()));
                card.setMediaSource(MEDIA_SOURCE_YT_SHORT);
                card.setExternalVideoId(video.id());
                card.setThumbnailUrl(thumbUrl);
                card.setDurationSecs((short) Math.max(1, Math.min(seg.durationSecs(), Short.MAX_VALUE)));
                card.setMediaStatus("ACTIVE");
                card.setLastCheckedAt(Instant.now());
                card.setContentJson(contentJson);
                card.setTags(tags);
                card.setStatus("PUBLISHED");
                card.setPublishedAt(video.snippet() != null ? video.snippet().publishedAt() : Instant.now());
                card.setLanguageCode(resolvedLang);
                card.setYtChannel(managedChannel);
                card.setYtViewCount(ytViews);
                card.setYtLikeCount(ytLikes);
                card.setQualityScore(qualityScore);

                Card saved = cardRepository.save(card);
                if (managedCfg.getSkill() != null) {
                    cardSkillRepository.save(new CardSkill(saved, managedCfg.getSkill()));
                }
                inserted++;
            }
        }

        managedCfg.setNextPageToken(batch.nextPageToken());
        managedCfg.setLastSyncedAt(Instant.now());

        YouTubeSyncRun run = new YouTubeSyncRun();
        run.setSyncConfig(managedCfg);
        run.setStatus("SUCCESS");
        run.setVideosFetched(videos.size());
        run.setVideosInserted(inserted);
        run.setVideosSkipped(skipped);
        run.setQuotaUnitsUsed(runQuota);
        run.setStartedAt(runStartedAt);
        run.setFinishedAt(Instant.now());
        runRepository.save(run);

        return new int[]{inserted, skipped};
    }

    @Transactional
    public Map<String, Object> verifyPublishedMedia(int batchSize) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            return Map.of("checked", 0, "markedUnavailable", 0, "note", "YOUTUBE_API_KEY missing");
        }

        List<Card> candidates = cardRepository.findOldestCheckedActiveYouTubeCards(
                PageRequest.of(0, Math.min(batchSize, 50))
        );
        if (candidates.isEmpty()) {
            return Map.of("checked", 0, "markedUnavailable", 0);
        }

        List<String> distinctIds = candidates.stream()
                .map(Card::getExternalVideoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<String, VideoItem> liveById = new HashMap<>();
        for (VideoItem item : apiClient.fetchVideoDetails(distinctIds)) {
            liveById.put(item.id(), item);
        }

        Instant now = Instant.now();
        for (Card c : candidates) {
            c.setLastCheckedAt(now);
            VideoItem live = liveById.get(c.getExternalVideoId());
            if (live != null && live.statistics() != null) {
                c.setYtViewCount(Math.max(0L, parseLongSafe(live.statistics().viewCount())));
                c.setYtLikeCount(Math.max(0L, parseLongSafe(live.statistics().likeCount())));
            }
        }

        List<String> deadIds = distinctIds.stream()
                .filter(id -> !liveById.containsKey(id) || !isPublicAndEmbeddable(liveById.get(id)))
                .toList();

        int invalidated = deadIds.isEmpty() ? 0 : cardRepository.markUnavailableByExternalVideoIds(deadIds);
        if (invalidated > 0) {
            cardRepository.refreshTopicPublishedCounts();
            cardRepository.refreshSkillPublishedCounts();
        }

        return Map.of(
                "checkedVideoIds", distinctIds.size(),
                "markedUnavailableCards", invalidated
        );
    }

    private boolean isPublicAndEmbeddable(VideoItem video) {
        if (video == null || video.status() == null) return false;
        return "public".equalsIgnoreCase(video.status().privacyStatus())
                && Boolean.TRUE.equals(video.status().embeddable());
    }

    private int parseIsoDurationSecs(VideoContentDetails details) {
        if (details == null || details.duration() == null) return 0;
        try {
            return (int) Duration.parse(details.duration()).getSeconds();
        } catch (Exception e) {
            return 0;
        }
    }

    private String resolveLanguage(VideoSnippet snippet, YouTubeChannel channel, String fallbackLang) {
        if (snippet != null && snippet.defaultAudioLanguage() != null) {
            String audio = snippet.defaultAudioLanguage().toLowerCase();
            if (audio.startsWith("hi")) return "HI";
            if (audio.startsWith("en")) return "EN";
        }
        if (channel != null && channel.getPrimaryLanguage() != null) {
            return channel.getPrimaryLanguage().toUpperCase();
        }
        return (fallbackLang != null && fallbackLang.equalsIgnoreCase("HI")) ? "HI" : "EN";
    }

    private BigDecimal computeQualityScore(long views, long likes, YouTubeChannel channel) {
        double base = (channel != null) ? (channel.getTrustTier() * 20.0) : 50.0;
        if (views > 0 && likes > 0) {
            double ratio = (double) likes / views;
            double bonus = Math.min(35.0, ratio * 600.0);
            base = Math.min(100.0, base + bonus);
        }
        return BigDecimal.valueOf(base).setScale(2, RoundingMode.HALF_UP);
    }

    private short resolveXpReward(String difficulty) {
        if ("ADVANCED".equalsIgnoreCase(difficulty)) return 20;
        if ("INTERMEDIATE".equalsIgnoreCase(difficulty)) return 15;
        return 10;
    }

    private String resolveBestThumbnail(VideoSnippet snippet) {
        if (snippet == null || snippet.thumbnails() == null) return null;
        for (String key : List.of("high", "medium", "default")) {
            Thumbnail t = snippet.thumbnails().get(key);
            if (t != null && t.url() != null) return t.url();
        }
        return null;
    }

    private String[] extractTags(VideoSnippet snippet) {
        if (snippet == null || snippet.tags() == null || snippet.tags().isEmpty()) {
            return new String[0];
        }
        return snippet.tags().stream().limit(10).toArray(String[]::new);
    }

    private String truncateSummary(String description) {
        if (description == null || description.isBlank()) return null;
        String clean = description.replaceAll("\\s+", " ").trim();
        return clean.length() > 300 ? clean.substring(0, 297) + "..." : clean;
    }

    private long parseLongSafe(String raw) {
        if (raw == null || raw.isBlank()) return 0L;
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}