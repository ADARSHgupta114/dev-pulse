package com.devpulse.devpulse.curriculum.controller;

import com.devpulse.devpulse.curriculum.dto.SkillResponse;
import com.devpulse.devpulse.curriculum.service.CurriculumService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final CurriculumService curriculumService;

    public SkillController(CurriculumService curriculumService) {
        this.curriculumService = curriculumService;
    }

    @GetMapping
    public ResponseEntity<List<SkillResponse>> getActiveSkills(
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) String category
    ) {
        return ResponseEntity.ok(curriculumService.getActiveSkills(topicId, category));
    }
}