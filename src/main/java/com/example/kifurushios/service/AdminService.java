package com.example.kifurushios.service;

import com.example.kifurushios.entity.Agent;
import com.example.kifurushios.entity.AgentStatus;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.ParcelRepository;
import jdk.jshell.Snippet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AgentRepository agentRepository;
    private final ParcelRepository parcelRepository;

    //Get all agent
    public List<Agent> getAllAgent(){
      return  agentRepository.findAll();
    }

    //Approve/Reject agent
    public String verifyAgent(Long agentId, String status){
        Agent agent = agentRepository.findById(agentId).orElseThrow(
                ()-> new RuntimeException("Agent not found")
        );

        if(status.equalsIgnoreCase("APPROVED")){
            agent.setStatus(AgentStatus.APPROVED);

        }else if (status.equalsIgnoreCase("REJECTED")){
            agent.setStatus(AgentStatus.REJECTED);
        }else {
            throw new RuntimeException("Invalid status. Use APPROVE OR REJECT");
        }

        agentRepository.save(agent);
        return "Agent" + agent.getShopName() + " is now " + agent.getStatus();
    }

    //SYSTEM WIDE STATS

    public Map<String, Object> getSystemStats(){
        long totalAgent = agentRepository.count();
        long totalParcel = parcelRepository.count();


        // Calculate the total money held by all the agent
        double totalCommissions = agentRepository.findAll().stream()
                .mapToDouble(agent ->agent.getCommissionBalance() != null ? agent.getCommissionBalance() : 0.0 )
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAgents", totalAgent);
        stats.put("totalParcels", totalParcel);
        stats.put("totalCommissionPending", totalCommissions);

        return stats;
    }

    // Get all Pending
    public List<Agent> getPendingAgents(){
        return agentRepository.findByStatus(AgentStatus.UNDER_REVIEW);
    }

    // Approve
    public void approveAgent(Long agentId){
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(()-> new RuntimeException("Agent not found"));

        agent.setStatus(AgentStatus.ACTIVE);
        agentRepository.save(agent);
    }
}
