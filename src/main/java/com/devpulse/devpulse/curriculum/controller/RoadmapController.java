package com.devpulse.devpulse.curriculum.controller;

import com.devpulse.devpulse.curriculum.dto.RoadmapDetailResponse;
import com.devpulse.devpulse.curriculum.dto.RoadmapSummaryResponse;
import com.devpulse.devpulse.curriculum.service.CurriculumService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roadmaps")
public class RoadmapController {

    private final CurriculumService curriculumService;

    public RoadmapController(CurriculumService curriculumService) {
        this.curriculumService = curriculumService;
    }

    @GetMapping
    public ResponseEntity<List<RoadmapSummaryResponse>> getPublishedRoadmaps(
            @RequestParam(required = false) String difficulty
    ) {
        return ResponseEntity.ok(curriculumService.getPublishedRoadmaps(difficulty));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<RoadmapDetailResponse> getRoadmapBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(curriculumService.getRoadmapBySlug(slug));
    }
}