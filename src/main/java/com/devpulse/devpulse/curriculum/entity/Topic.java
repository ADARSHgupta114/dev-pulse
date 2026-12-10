package com.devpulse.devpulse.curriculum.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "topics")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "icon_name", length = 60)
    private String iconName;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "accent_color", length = 7)
    private String accentColor;

    @Column(name = "display_order", nullable = false)
    private Short displayOrder = 0;

    @Column(name = "published_card_count", nullable = false)
    private Integer publishedCardCount = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIconName() { return iconName; }
    public String getAccentColor() { return accentColor; }
    public Short getDisplayOrder() { return displayOrder; }
    public Integer getPublishedCardCount() { return publishedCardCount; }
    public Boolean getIsActive() { return isActive; }
    public Instant getCreatedAt() { return createdAt; }
}