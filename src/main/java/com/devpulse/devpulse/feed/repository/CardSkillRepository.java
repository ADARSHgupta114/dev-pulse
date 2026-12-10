package com.devpulse.devpulse.feed.repository;

import com.devpulse.devpulse.feed.entity.CardSkill;
import com.devpulse.devpulse.feed.entity.CardSkillId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CardSkillRepository extends JpaRepository<CardSkill, CardSkillId> {

    @Query("SELECT cs FROM CardSkill cs JOIN FETCH cs.skill WHERE cs.card.id IN :cardIds")
    List<CardSkill> findAllByCardIdsWithSkill(@Param("cardIds") Collection<UUID> cardIds);
}