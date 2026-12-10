package com.devpulse.devpulse.feed.repository;

import com.devpulse.devpulse.feed.entity.Card;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, UUID> {

    boolean existsBySlug(String slug);

    @Query("""
        SELECT c FROM Card c
        WHERE c.mediaSource = 'YOUTUBE_SHORT'
          AND c.status = 'PUBLISHED'
          AND c.mediaStatus = 'ACTIVE'
          AND c.deletedAt IS NULL
        ORDER BY c.lastCheckedAt ASC NULLS FIRST
        """)
    List<Card> findOldestCheckedActiveYouTubeCards(Pageable pageable);

    @Modifying
    @Query("""
        UPDATE Card c
        SET c.mediaStatus = 'UNAVAILABLE', c.lastCheckedAt = CURRENT_TIMESTAMP, c.updatedAt = CURRENT_TIMESTAMP
        WHERE c.externalVideoId IN :videoIds AND c.mediaSource = 'YOUTUBE_SHORT'
        """)
    int markUnavailableByExternalVideoIds(@Param("videoIds") List<String> videoIds);

    @Modifying
    @Query(value = """
        UPDATE topics t
        SET published_card_count = (
            SELECT COUNT(*) FROM cards c
            WHERE c.topic_id = t.id
              AND c.status = 'PUBLISHED'
              AND c.media_status = 'ACTIVE'
              AND c.deleted_at IS NULL
        )
        """, nativeQuery = true)
    void refreshTopicPublishedCounts();

    @Modifying
    @Query(value = """
        UPDATE skills s
        SET published_card_count = (
            SELECT COUNT(*)
            FROM card_skills cs
            JOIN cards c ON c.id = cs.card_id
            WHERE cs.skill_id = s.id
              AND c.status = 'PUBLISHED'
              AND c.media_status = 'ACTIVE'
              AND c.deleted_at IS NULL
        )
        """, nativeQuery = true)
    void refreshSkillPublishedCounts();
}