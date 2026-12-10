package com.devpulse.devpulse.curriculum.repository;

import com.devpulse.devpulse.curriculum.entity.Roadmap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {

    List<Roadmap> findAllByIsPublishedTrueOrderByIdAsc();

    List<Roadmap> findAllByIsPublishedTrueAndDifficultyIgnoreCaseOrderByIdAsc(String difficulty);

    Optional<Roadmap> findBySlugAndIsPublishedTrue(String slug);
}