package com.devpulse.devpulse.curriculum.repository;

import com.devpulse.devpulse.curriculum.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    @Query("""
        SELECT s FROM Skill s
        LEFT JOIN FETCH s.topic t
        WHERE s.isActive = true
          AND (:topicId IS NULL OR t.id = :topicId)
          AND (:category IS NULL OR s.category = :category)
        ORDER BY t.displayOrder ASC NULLS LAST, s.name ASC
        """)
    List<Skill> findActiveSkills(
            @Param("topicId") Long topicId,
            @Param("category") String category
    );
}