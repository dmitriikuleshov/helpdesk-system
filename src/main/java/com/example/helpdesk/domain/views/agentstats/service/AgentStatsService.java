package com.example.helpdesk.domain.views.agentstats.service;

import com.example.helpdesk.domain.views.agentstats.entity.AgentStats;
import com.example.helpdesk.domain.views.agentstats.repository.AgentStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AgentStatsService {

    private final AgentStatsRepository repository;

    public Optional<AgentStats> getAgentStatsById(Long agentId) {
        return repository.findById(agentId);
    }

    public List<AgentStats> getActiveAgents() {
        return repository.findByAgentIsActive(true);
    }

    public List<AgentStats> getInactiveAgents() {
        return repository.findByAgentIsActive(false);
    }

    public Optional<AgentStats> getAgentStatsByEmail(String email) {
        List<AgentStats> results = repository.findByAgentEmail(email);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<AgentStats> getOverloadedAgents(Long threshold) {
        return repository.findAgentsWithHighWorkload(threshold);
    }
}
