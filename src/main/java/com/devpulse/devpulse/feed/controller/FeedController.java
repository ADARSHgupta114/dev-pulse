package com.devpulse.devpulse.feed.controller;

import com.devpulse.devpulse.feed.dto.FeedCardResponse;
import com.devpulse.devpulse.feed.dto.FeedPageResponse;
import com.devpulse.devpulse.feed.service.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    @GetMapping
    public ResponseEntity<FeedPageResponse> getFeed(
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long skillId,
            @RequestParam(defaultValue = "BOTH") String lang,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        return ResponseEntity.ok(feedService.getFeed(topicId, skillId, lang, difficulty, cursor, limit));
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<FeedCardResponse> getCard(@PathVariable UUID cardId) {
        return ResponseEntity.ok(feedService.getCardById(cardId));
    }
}