package com.devpulse.devpulse.ingestion.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ChapterClipExtractor {

    private static final Pattern TIMESTAMP_PATTERN =
            Pattern.compile("(?m)^\\s*(?:[-*•]\\s*)?(?:(\\d{1,2}):)?(\\d{1,2}):(\\d{2})\\s*[-–:|]?\\s*(.+)$");

    private static final int MIN_CLIP_SECONDS = 15;
    private static final int MAX_CLIP_SECONDS = 180;

    public record ClipSegment(String cardType, boolean chapterClip, String title, int startSecs, int endSecs) {
        public int durationSecs() {
            return endSecs - startSecs;
        }
    }

    public List<ClipSegment> extractSegments(String videoTitle, String description, int totalDurationSecs) {
        if (totalDurationSecs < MIN_CLIP_SECONDS) {
            return List.of();
        }

        if (totalDurationSecs <= MAX_CLIP_SECONDS) {
            return List.of(new ClipSegment("YOUTUBE_SHORT", false, cleanTitle(videoTitle), 0, totalDurationSecs));
        }

        if (description == null || description.isBlank()) {
            return List.of();
        }

        List<RawChapter> chapters = parseChapters(description);
        if (chapters.size() < 2) {
            return List.of();
        }

        List<ClipSegment> segments = new ArrayList<>();
        for (int i = 0; i < chapters.size(); i++) {
            RawChapter current = chapters.get(i);
            int nextStart = (i + 1 < chapters.size()) ? chapters.get(i + 1).startSecs : totalDurationSecs;
            int rawLength = nextStart - current.startSecs;

            if (rawLength < MIN_CLIP_SECONDS) continue;

            int clippedEnd = current.startSecs + Math.min(rawLength, MAX_CLIP_SECONDS);
            String combinedTitle = cleanTitle(current.label + " — " + videoTitle);
            segments.add(new ClipSegment("YOUTUBE_SHORT", true, combinedTitle, current.startSecs, clippedEnd));
        }
        return segments;
    }

    private List<RawChapter> parseChapters(String description) {
        Matcher matcher = TIMESTAMP_PATTERN.matcher(description);
        List<RawChapter> result = new ArrayList<>();
        int lastStart = -1;

        while (matcher.find()) {
            int hours = matcher.group(1) != null ? Integer.parseInt(matcher.group(1)) : 0;
            int minutes = Integer.parseInt(matcher.group(2));
            int seconds = Integer.parseInt(matcher.group(3));
            String label = matcher.group(4).trim();

            int totalSecs = hours * 3600 + minutes * 60 + seconds;
            if (totalSecs > lastStart && !label.isBlank()) {
                result.add(new RawChapter(totalSecs, label));
                lastStart = totalSecs;
            }
        }
        return result;
    }

    private String cleanTitle(String raw) {
        String trimmed = raw.replaceAll("\\s+", " ").trim();
        return trimmed.length() > 220 ? trimmed.substring(0, 217) + "..." : trimmed;
    }

    private record RawChapter(int startSecs, String label) {}
}