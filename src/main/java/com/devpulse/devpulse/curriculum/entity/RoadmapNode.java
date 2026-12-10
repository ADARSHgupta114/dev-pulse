package com.devpulse.devpulse.curriculum.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "roadmap_nodes")
public class RoadmapNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "roadmap_id", nullable = false)
    private Roadmap roadmap;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(name = "parent_node_id")
    private Long parentNodeId;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "node_order", nullable = false)
    private Short nodeOrder;

    @Column(name = "difficulty", nullable = false, length = 20)
    private String difficulty;

    @Column(name = "target_video_count", nullable = false)
    private Short targetVideoCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Long getId() { return id; }
    public Roadmap getRoadmap() { return roadmap; }
    public Topic getTopic() { return topic; }
    public Skill getSkill() { return skill; }
    public Long getParentNodeId() { return parentNodeId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Short getNodeOrder() { return nodeOrder; }
    public String getDifficulty() { return difficulty; }
    public Short getTargetVideoCount() { return targetVideoCount; }
    public Instant getCreatedAt() { return createdAt; }
}