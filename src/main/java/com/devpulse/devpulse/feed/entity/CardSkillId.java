package com.devpulse.devpulse.feed.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class CardSkillId implements Serializable {

    @Column(name = "card_id")
    private UUID cardId;

    @Column(name = "skill_id")
    private Long skillId;
}