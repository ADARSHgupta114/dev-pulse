package com.devpulse.devpulse.ingestion.repository;

import com.devpulse.devpulse.ingestion.entity.YouTubeChannel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface YouTubeChannelRepository extends JpaRepository<YouTubeChannel, Long> {
    List<YouTubeChannel> findAllByIsActiveTrue();
}