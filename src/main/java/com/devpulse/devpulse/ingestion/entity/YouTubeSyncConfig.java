package com.devpulse.devpulse.ingestion.entity;

import com.devpulse.devpulse.curriculum.entity.Skill;
import com.devpulse.devpulse.curriculum.entity.Topic;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "youtube_sync_configs")
public class YouTubeSyncConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(name = "language_code", nullable = false)
    private String languageCode;

    @Column(name = "difficulty", nullable = false)
    private String difficulty = "BEGINNER";

    @Column(name = "search_query", nullable = false)
    private String searchQuery;

    @Column(name = "video_duration_type", nullable = false)
    private String videoDurationType = "SHORT";

    @Column(name = "target_video_count", nullable = false)
    private Integer targetVideoCount = 25;

    @Column(name = "next_page_token")
    private String nextPageToken;

    @Column(name = "sync_interval_hours", nullable = false)
    private Short syncIntervalHours = 72;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}