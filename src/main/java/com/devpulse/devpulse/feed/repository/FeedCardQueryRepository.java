package com.devpulse.devpulse.feed.repository;

import com.devpulse.devpulse.feed.entity.Card;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class FeedCardQueryRepository {

    private final EntityManager entityManager;

    public List<Card> findFeedPage(
            Long topicId,
            Long skillId,
            String languageCode,
            String difficulty,
            BigDecimal cursorScore,
            UUID cursorId,
            int fetchSize
    ) {
        StringBuilder jpql = new StringBuilder("""
            SELECT c FROM Card c
            JOIN FETCH c.topic t
            LEFT JOIN FETCH c.ytChannel ch
            WHERE c.status = 'PUBLISHED'
              AND c.mediaStatus = 'ACTIVE'
              AND c.deletedAt IS NULL
            """);

        Map<String, Object> params = new LinkedHashMap<>();

        if (topicId != null) {
            jpql.append(" AND t.id = :topicId");
            params.put("topicId", topicId);
        }

        if (skillId != null) {
            jpql.append(" AND EXISTS (SELECT 1 FROM CardSkill cs WHERE cs.card.id = c.id AND cs.skill.id = :skillId)");
            params.put("skillId", skillId);
        }

        if (languageCode != null && !languageCode.equalsIgnoreCase("BOTH")) {
            jpql.append(" AND c.languageCode = :languageCode");
            params.put("languageCode", languageCode.toUpperCase());
        }

        if (difficulty != null && !difficulty.isBlank()) {
            jpql.append(" AND c.difficulty = :difficulty");
            params.put("difficulty", difficulty.toUpperCase());
        }

        if (cursorScore != null && cursorId != null) {
            jpql.append(" AND (c.qualityScore < :cursorScore OR (c.qualityScore = :cursorScore AND c.id < :cursorId))");
            params.put("cursorScore", cursorScore);
            params.put("cursorId", cursorId);
        }

        jpql.append(" ORDER BY c.qualityScore DESC, c.id DESC");

        TypedQuery<Card> query = entityManager.createQuery(jpql.toString(), Card.class);
        params.forEach(query::setParameter);
        query.setMaxResults(fetchSize);

        return query.getResultList();
    }

    public Optional<Card> findPublishedByIdWithRelations(UUID cardId) {
        List<Card> results = entityManager.createQuery("""
                SELECT c FROM Card c
                JOIN FETCH c.topic t
                LEFT JOIN FETCH c.ytChannel ch
                WHERE c.id = :cardId
                  AND c.status = 'PUBLISHED'
                  AND c.mediaStatus = 'ACTIVE'
                  AND c.deletedAt IS NULL
                """, Card.class)
                .setParameter("cardId", cardId)
                .setMaxResults(1)
                .getResultList();

        return results.stream().findFirst();
    }
}