package com.devpulse.devpulse.ingestion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "youtube_sync_runs")
public class YouTubeSyncRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sync_config_id")
    private YouTubeSyncConfig syncConfig;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "channel_id")
    private YouTubeChannel channel;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "videos_fetched", nullable = false)
    private Integer videosFetched = 0;

    @Column(name = "videos_inserted", nullable = false)
    private Integer videosInserted = 0;

    @Column(name = "videos_skipped", nullable = false)
    private Integer videosSkipped = 0;

    @Column(name = "quota_units_used", nullable = false)
    private Integer quotaUnitsUsed = 0;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt = Instant.now();

    @Column(name = "finished_at")
    private Instant finishedAt;
}