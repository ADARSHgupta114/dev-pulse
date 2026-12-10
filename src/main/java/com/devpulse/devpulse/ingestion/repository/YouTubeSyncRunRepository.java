package com.devpulse.devpulse.ingestion.repository;

import com.devpulse.devpulse.ingestion.entity.YouTubeSyncRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface YouTubeSyncRunRepository extends JpaRepository<YouTubeSyncRun, Long> {

    @Query("SELECT COALESCE(SUM(r.quotaUnitsUsed), 0) FROM YouTubeSyncRun r WHERE r.startedAt >= :since")
    int sumQuotaUsedSince(@Param("since") Instant since);
}