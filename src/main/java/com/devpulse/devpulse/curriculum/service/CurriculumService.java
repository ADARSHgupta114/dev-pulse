package com.devpulse.devpulse.curriculum.service;

import com.devpulse.devpulse.curriculum.dto.*;
import com.devpulse.devpulse.curriculum.entity.Roadmap;
import com.devpulse.devpulse.curriculum.entity.RoadmapNode;
import com.devpulse.devpulse.curriculum.entity.Skill;
import com.devpulse.devpulse.curriculum.entity.Topic;
import com.devpulse.devpulse.curriculum.exception.CurriculumNotFoundException;
import com.devpulse.devpulse.curriculum.repository.RoadmapNodeRepository;
import com.devpulse.devpulse.curriculum.repository.RoadmapRepository;
import com.devpulse.devpulse.curriculum.repository.SkillRepository;
import com.devpulse.devpulse.curriculum.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CurriculumService {

    private final TopicRepository topicRepository;
    private final SkillRepository skillRepository;
    private final RoadmapRepository roadmapRepository;
    private final RoadmapNodeRepository roadmapNodeRepository;

    public CurriculumService(
            TopicRepository topicRepository,
            SkillRepository skillRepository,
            RoadmapRepository roadmapRepository,
            RoadmapNodeRepository roadmapNodeRepository
    ) {
        this.topicRepository = topicRepository;
        this.skillRepository = skillRepository;
        this.roadmapRepository = roadmapRepository;
        this.roadmapNodeRepository = roadmapNodeRepository;
    }

    public List<TopicResponse> getActiveTopics() {
        return topicRepository.findAllByIsActiveTrueOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(this::toTopicResponse)
                .toList();
    }

    public TopicResponse getTopicBySlug(String slug) {
        Topic topic = topicRepository.findBySlugAndIsActiveTrue(slug)
                .orElseThrow(() -> new CurriculumNotFoundException("Topic not found: " + slug));
        return toTopicResponse(topic);
    }

    public List<SkillResponse> getActiveSkills(Long topicId, String category) {
        String normalizedCategory = (category != null && !category.isBlank())
                ? category.trim().toUpperCase()
                : null;

        return skillRepository.findActiveSkills(topicId, normalizedCategory)
                .stream()
                .map(this::toSkillResponse)
                .toList();
    }

    public List<RoadmapSummaryResponse> getPublishedRoadmaps(String difficulty) {
        List<Roadmap> roadmaps = (difficulty != null && !difficulty.isBlank())
                ? roadmapRepository.findAllByIsPublishedTrueAndDifficultyIgnoreCaseOrderByIdAsc(difficulty.trim())
                : roadmapRepository.findAllByIsPublishedTrueOrderByIdAsc();

        if (roadmaps.isEmpty()) {
            return List.of();
        }

        List<Long> roadmapIds = roadmaps.stream().map(Roadmap::getId).toList();
        Map<Long, int[]> statsByRoadmapId = new HashMap<>();

        for (Object[] row : roadmapNodeRepository.summarizeByRoadmapIds(roadmapIds)) {
            Long roadmapId = ((Number) row[0]).longValue();
            int nodeCount = ((Number) row[1]).intValue();
            int totalVideos = ((Number) row[2]).intValue();
            statsByRoadmapId.put(roadmapId, new int[]{nodeCount, totalVideos});
        }

        return roadmaps.stream()
                .map(r -> {
                    int[] stats = statsByRoadmapId.getOrDefault(r.getId(), new int[]{0, 0});
                    return new RoadmapSummaryResponse(
                            r.getId(),
                            r.getSlug(),
                            r.getTitle(),
                            r.getDescription(),
                            r.getTargetRole(),
                            r.getDifficulty(),
                            r.getEstHours(),
                            stats[0],
                            stats[1]
                    );
                })
                .toList();
    }

    public RoadmapDetailResponse getRoadmapBySlug(String slug) {
        Roadmap roadmap = roadmapRepository.findBySlugAndIsPublishedTrue(slug)
                .orElseThrow(() -> new CurriculumNotFoundException("Roadmap not found: " + slug));

        List<RoadmapNodeResponse> nodes = roadmapNodeRepository.findOrderedNodesWithDetails(roadmap.getId())
                .stream()
                .map(this::toNodeResponse)
                .toList();

        int totalVideos = nodes.stream()
                .mapToInt(RoadmapNodeResponse::targetVideoCount)
                .sum();

        return new RoadmapDetailResponse(
                roadmap.getId(),
                roadmap.getSlug(),
                roadmap.getTitle(),
                roadmap.getDescription(),
                roadmap.getTargetRole(),
                roadmap.getDifficulty(),
                roadmap.getEstHours(),
                totalVideos,
                nodes
        );
    }

    private TopicResponse toTopicResponse(Topic t) {
        return new TopicResponse(
                t.getId(),
                t.getSlug(),
                t.getName(),
                t.getDescription(),
                t.getIconName(),
                t.getAccentColor(),
                t.getDisplayOrder(),
                t.getPublishedCardCount()
        );
    }

    private SkillResponse toSkillResponse(Skill s) {
        Topic topic = s.getTopic();
        return new SkillResponse(
                s.getId(),
                topic != null ? topic.getId() : null,
                topic != null ? topic.getSlug() : null,
                topic != null ? topic.getName() : null,
                s.getSlug(),
                s.getName(),
                s.getCategory(),
                s.getPublishedCardCount()
        );
    }

    private RoadmapNodeResponse toNodeResponse(RoadmapNode n) {
        Topic topic = n.getTopic();
        Skill skill = n.getSkill();
        return new RoadmapNodeResponse(
                n.getId(),
                n.getParentNodeId(),
                n.getNodeOrder(),
                n.getTitle(),
                n.getDescription(),
                n.getDifficulty(),
                n.getTargetVideoCount(),
                topic.getId(),
                topic.getSlug(),
                topic.getName(),
                skill != null ? skill.getId() : null,
                skill != null ? skill.getSlug() : null,
                skill != null ? skill.getName() : null
        );
    }
}