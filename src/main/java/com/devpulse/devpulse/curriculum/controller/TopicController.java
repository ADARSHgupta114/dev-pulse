package com.devpulse.devpulse.curriculum.controller;

import com.devpulse.devpulse.curriculum.dto.TopicResponse;
import com.devpulse.devpulse.curriculum.service.CurriculumService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/topics")
public class TopicController {

    private final CurriculumService curriculumService;

    public TopicController(CurriculumService curriculumService) {
        this.curriculumService = curriculumService;
    }

    @GetMapping
    public ResponseEntity<List<TopicResponse>> getActiveTopics() {
        return ResponseEntity.ok(curriculumService.getActiveTopics());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<TopicResponse> getTopicBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(curriculumService.getTopicBySlug(slug));
    }
}