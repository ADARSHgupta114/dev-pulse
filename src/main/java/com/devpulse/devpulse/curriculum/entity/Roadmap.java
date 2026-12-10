package com.devpulse.devpulse.curriculum.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "roadmaps")
public class Roadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_role", length = 100)
    private String targetRole;

    @Column(name = "difficulty", nullable = false, length = 20)
    private String difficulty;

    @Column(name = "est_hours")
    private Short estHours;

    @Column(name = "is_published", nullable = false)
    private Boolean isPublished = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTargetRole() { return targetRole; }
    public String getDifficulty() { return difficulty; }
    public Short getEstHours() { return estHours; }
    public Boolean getIsPublished() { return isPublished; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}