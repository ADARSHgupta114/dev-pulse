package com.devpulse.devpulse.feed.entity;

import com.devpulse.devpulse.curriculum.entity.Topic;
import com.devpulse.devpulse.ingestion.entity.YouTubeChannel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @Column(name = "author_id")
    private UUID authorId;

    @Column(name = "slug", nullable = false)
    private String slug;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "summary")
    private String summary;

    @Column(name = "card_type", nullable = false)
    private String cardType;

    @Column(name = "difficulty", nullable = false)
    private String difficulty = "BEGINNER";

    @Column(name = "est_read_secs", nullable = false)
    private Short estReadSecs = 45;

    @Column(name = "xp_reward", nullable = false)
    private Short xpReward = 10;

    @Column(name = "media_source", nullable = false)
    private String mediaSource = "NONE";

    @Column(name = "external_video_id")
    private String externalVideoId;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "duration_secs")
    private Short durationSecs;

    @Column(name = "media_status", nullable = false)
    private String mediaStatus = "ACTIVE";

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content_json", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> contentJson = new HashMap<>();

    @Column(name = "tags", columnDefinition = "text[]", nullable = false)
    private String[] tags = new String[0];

    @Column(name = "status", nullable = false)
    private String status = "DRAFT";

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0;

    @Column(name = "bookmark_count", nullable = false)
    private Integer bookmarkCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "language_code", nullable = false)
    private String languageCode = "EN";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "yt_channel_id")
    private YouTubeChannel ytChannel;

    @Column(name = "yt_view_count", nullable = false)
    private Long ytViewCount = 0L;

    @Column(name = "yt_like_count", nullable = false)
    private Long ytLikeCount = 0L;

    @Column(name = "quality_score", nullable = false)
    private BigDecimal qualityScore = new BigDecimal("50.00");

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}