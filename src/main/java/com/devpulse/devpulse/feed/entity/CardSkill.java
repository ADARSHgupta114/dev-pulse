package com.devpulse.devpulse.feed.entity;

import com.devpulse.devpulse.curriculum.entity.Skill;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "card_skills")
public class CardSkill {

    @EmbeddedId
    private CardSkillId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("cardId")
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    public CardSkill(Card card, Skill skill) {
        this.card = card;
        this.skill = skill;
        this.id = new CardSkillId(card.getId(), skill.getId());
    }
}