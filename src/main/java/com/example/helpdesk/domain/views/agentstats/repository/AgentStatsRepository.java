package com.example.helpdesk.domain.views.agentstats.repository;

import com.example.helpdesk.domain.views.agentstats.entity.AgentStats;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentStatsRepository extends ReadOnlyRepository<AgentStats, Long> {

    List<AgentStats> findByAgentIsActive(Boolean isActive);

    List<AgentStats> findByAgentEmail(String email);

    @Query("""
            SELECT a FROM AgentStats a
            WHERE a.openTickets > :threshold
            ORDER BY a.openTickets DESC
           """)
    List<AgentStats> findAgentsWithHighWorkload(@Param("threshold") Long threshold);
}
