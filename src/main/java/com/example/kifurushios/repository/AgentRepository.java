package com.example.kifurushios.repository;

import com.example.kifurushios.entity.Agent;
import com.example.kifurushios.entity.AgentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    Optional<Agent> findByUserId(Long userId);
    List<Agent> findByStatus(AgentStatus status);

    @Query(value = """
        SELECT * FROM agent 
        WHERE status = 'ACTIVE' 
        AND shop_open = true 
        AND (
            6371 * acos(
                cos(radians(:customerLat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:customerLon)) + 
                sin(radians(:customerLat)) * sin(radians(latitude))
            )
        ) <= :radius
        ORDER BY (
            6371 * acos(
                cos(radians(:customerLat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:customerLon)) + 
                sin(radians(:customerLat)) * sin(radians(latitude))
            )
        ) ASC
        """, nativeQuery = true)
    List<Agent> findNearbyActiveAgents(
            @Param("customerLat") double customerLat,
            @Param("customerLon") double customerLon,
            @Param("radius") double radius
    );


}
