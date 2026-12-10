package com.devpulse.devpulse.ingestion.repository;

import com.devpulse.devpulse.ingestion.entity.YouTubeSyncConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface YouTubeSyncConfigRepository extends JpaRepository<YouTubeSyncConfig, Long> {

    @Query("""
        SELECT cfg FROM YouTubeSyncConfig cfg
        JOIN FETCH cfg.topic
        LEFT JOIN FETCH cfg.skill
        WHERE cfg.isActive = true
        ORDER BY cfg.id ASC
        """)
    List<YouTubeSyncConfig> findAllActiveWithAssociations();
}