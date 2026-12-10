package com.devpulse.devpulse.curriculum.repository;

import com.devpulse.devpulse.curriculum.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findAllByIsActiveTrueOrderByDisplayOrderAscNameAsc();

    Optional<Topic> findBySlugAndIsActiveTrue(String slug);
}