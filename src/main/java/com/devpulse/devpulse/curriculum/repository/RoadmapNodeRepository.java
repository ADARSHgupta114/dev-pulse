package com.devpulse.devpulse.curriculum.repository;

import com.devpulse.devpulse.curriculum.entity.RoadmapNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoadmapNodeRepository extends JpaRepository<RoadmapNode, Long> {

    @Query("""
        SELECT rn FROM RoadmapNode rn
        JOIN FETCH rn.topic t
        LEFT JOIN FETCH rn.skill s
        WHERE rn.roadmap.id = :roadmapId
        ORDER BY rn.nodeOrder ASC
        """)
    List<RoadmapNode> findOrderedNodesWithDetails(@Param("roadmapId") Long roadmapId);

    @Query("""
        SELECT rn.roadmap.id, COUNT(rn), COALESCE(SUM(rn.targetVideoCount), 0)
        FROM RoadmapNode rn
        WHERE rn.roadmap.id IN :roadmapIds
        GROUP BY rn.roadmap.id
        """)
    List<Object[]> summarizeByRoadmapIds(@Param("roadmapIds") List<Long> roadmapIds);
}