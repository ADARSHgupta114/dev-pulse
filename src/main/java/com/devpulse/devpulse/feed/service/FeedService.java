package com.devpulse.devpulse.feed.service;

import com.devpulse.devpulse.feed.dto.FeedCardResponse;
import com.devpulse.devpulse.feed.dto.FeedCardResponse.CardStats;
import com.devpulse.devpulse.feed.dto.FeedCardResponse.SkillBadge;
import com.devpulse.devpulse.feed.dto.FeedCardResponse.TopicBadge;
import com.devpulse.devpulse.feed.dto.FeedPageResponse;
import com.devpulse.devpulse.feed.dto.FeedPageResponse.FeedMeta;
import com.devpulse.devpulse.feed.entity.Card;
import com.devpulse.devpulse.feed.entity.CardSkill;
import com.devpulse.devpulse.feed.repository.CardSkillRepository;
import com.devpulse.devpulse.feed.repository.FeedCardQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedService {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 30;

    private final FeedCardQueryRepository feedQueryRepository;
    private final CardSkillRepository cardSkillRepository;

    @Transactional(readOnly = true)
    public FeedPageResponse getFeed(
            Long topicId,
            Long skillId,
            String lang,
            String difficulty,
            String cursor,
            Integer limit
    ) {
        int pageSize = (limit == null || limit < 1) ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);
        String normalizedLang = normalizeLanguage(lang);
        String normalizedDifficulty = normalizeDifficulty(difficulty);
        DecodedCursor decoded = decodeCursor(cursor);

        // Fetch limit + 1 to detect whether another page exists without a COUNT(*) query
        List<Card> fetched = feedQueryRepository.findFeedPage(
                topicId,
                skillId,
                normalizedLang,
                normalizedDifficulty,
                decoded != null ? decoded.qualityScore() : null,
                decoded != null ? decoded.cardId() : null,
                pageSize + 1
        );

        boolean hasMore = fetched.size() > pageSize;
        List<Card> pageCards = hasMore ? fetched.subList(0, pageSize) : fetched;

        Map<UUID, List<SkillBadge>> skillsByCardId = loadSkillsMap(pageCards);

        List<FeedCardResponse> items = pageCards.stream()
                .map(card -> toDto(card, skillsByCardId.getOrDefault(card.getId(), List.of())))
                .toList();

        String nextCursor = null;
        if (hasMore && !pageCards.isEmpty()) {
            Card last = pageCards.get(pageCards.size() - 1);
            nextCursor = encodeCursor(last.getQualityScore(), last.getId());
        }

        return new FeedPageResponse(
                items,
                nextCursor,
                hasMore,
                new FeedMeta(topicId, skillId, normalizedLang, normalizedDifficulty, items.size())
        );
    }

    @Transactional(readOnly = true)
    public FeedCardResponse getCardById(UUID cardId) {
        Card card = feedQueryRepository.findPublishedByIdWithRelations(cardId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));

        List<SkillBadge> skills = loadSkillsMap(List.of(card)).getOrDefault(card.getId(), List.of());
        return toDto(card, skills);
    }

    private Map<UUID, List<SkillBadge>> loadSkillsMap(List<Card> cards) {
        if (cards.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UUID> ids = cards.stream().map(Card::getId).toList();
        return cardSkillRepository.findAllByCardIdsWithSkill(ids).stream()
                .collect(Collectors.groupingBy(
                        cs -> cs.getCard().getId(),
                        Collectors.mapping(
                                cs -> new SkillBadge(
                                        cs.getSkill().getId(),
                                        cs.getSkill().getSlug(),
                                        cs.getSkill().getName()
                                ),
                                Collectors.toList()
                        )
                ));
    }

    private FeedCardResponse toDto(Card card, List<SkillBadge> skills) {
        Map<String, Object> content = card.getContentJson() != null ? card.getContentJson() : Map.of();

        int startSecs = extractInt(content.get("startSecs"), 0);
        int defaultEnd = card.getDurationSecs() != null ? card.getDurationSecs() : 60;
        int endSecs = extractInt(content.get("endSecs"), defaultEnd);

        String embedUrl = extractString(content.get("embedUrl"));
        if ((embedUrl == null || embedUrl.isBlank()) && card.getExternalVideoId() != null) {
            embedUrl = "https://www.youtube.com/embed/" + card.getExternalVideoId()
                    + "?start=" + startSecs + "&end=" + endSecs;
        }

        String channelTitle = extractString(content.get("channelTitle"));
        if ((channelTitle == null || channelTitle.isBlank()) && card.getYtChannel() != null) {
            channelTitle = card.getYtChannel().getChannelName();
        }

        List<String> tags = card.getTags() != null ? List.of(card.getTags()) : List.of();

        return new FeedCardResponse(
                card.getId(),
                card.getSlug(),
                card.getTitle(),
                card.getSummary(),
                card.getCardType(),
                card.getDifficulty(),
                card.getLanguageCode(),
                card.getDurationSecs(),
                card.getXpReward(),
                card.getExternalVideoId(),
                embedUrl,
                startSecs,
                endSecs,
                card.getThumbnailUrl(),
                channelTitle,
                tags,
                new TopicBadge(card.getTopic().getId(), card.getTopic().getSlug(), card.getTopic().getName()),
                skills,
                new CardStats(
                        card.getViewCount(),
                        card.getLikeCount(),
                        card.getBookmarkCount(),
                        card.getYtViewCount(),
                        card.getYtLikeCount(),
                        card.getQualityScore()
                ),
                card.getPublishedAt()
        );
    }

    private String normalizeLanguage(String lang) {
        if (lang == null || lang.isBlank()) return "BOTH";
        String upper = lang.trim().toUpperCase();
        if (upper.equals("EN") || upper.equals("HI") || upper.equals("BOTH")) {
            return upper;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "lang must be EN, HI, or BOTH");
    }

    private String normalizeDifficulty(String difficulty) {
        if (difficulty == null || difficulty.isBlank()) return null;
        String upper = difficulty.trim().toUpperCase();
        if (upper.equals("BEGINNER") || upper.equals("INTERMEDIATE") || upper.equals("ADVANCED")) {
            return upper;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "difficulty must be BEGINNER, INTERMEDIATE, or ADVANCED");
    }

    private String encodeCursor(BigDecimal qualityScore, UUID cardId) {
        String raw = qualityScore.toPlainString() + ":" + cardId;
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private DecodedCursor decodeCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) return null;
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Malformed cursor");
            }
            return new DecodedCursor(new BigDecimal(parts[0]), UUID.fromString(parts[1]));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid feed cursor");
        }
    }

    private int extractInt(Object val, int fallback) {
        if (val instanceof Number n) return n.intValue();
        if (val instanceof String s) {
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ignored) {}
        }
        return fallback;
    }

    private String extractString(Object val) {
        return val instanceof String s ? s : null;
    }

    private record DecodedCursor(BigDecimal qualityScore, UUID cardId) {}
}