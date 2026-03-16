package com.example.kifurushios.service;

import com.example.kifurushios.dto.AgentDashboardResponse;
import com.example.kifurushios.dto.AgentOnboardingRequest;
import com.example.kifurushios.dto.AgentUpdateRequest;
import com.example.kifurushios.dto.NearbyAgentResponse;
import com.example.kifurushios.entity.*;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.ParcelRepository;
import com.example.kifurushios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class
AgentService {

    private final AgentRepository agentRepository;
    private final UserRepository userRepository;
    private final ParcelRepository parcelRepository;



    public String onboardAgent(String username, AgentOnboardingRequest agentOnboardingRequest) {
        // Find user who is logged in
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if they already have an agent profile
        if(agentRepository.findByUserId(user.getId()).isPresent())
            throw new RuntimeException("Agent already exists");

        // Create the agent profile
        Agent agent = new Agent();
        agent.setUser(user);
        agent.setShopName(agentOnboardingRequest.getShopName());
        agent.setBusinessPermitUrl(agentOnboardingRequest.getBusinessPermitUrl());
        agent.setLatitude(agentOnboardingRequest.getLatitude());
        agent.setLongitude(agentOnboardingRequest.getLongitude());
        agent.setCommissionBalance(0.0);

        agent.setStatus(AgentStatus.UNDER_REVIEW); // set the status to under_review after onboarding by default
        agent.setShopOpen(false); // Closed until approved.

        agentRepository.save(agent);

        return "Agent successfully onboarded, Shop registered";
    }

    public AgentDashboardResponse getAgentStats(String username){
        // Find the logged in agent

        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new RuntimeException("User not found")
        );

        Agent agent = agentRepository.findByUserId(user.getId()).orElseThrow(
                () -> new RuntimeException("Agent not found")
        );

        //Security check, if not active block access
        if(agent.getStatus() != AgentStatus.ACTIVE){
            throw new RuntimeException("Account is not active");
        }

        //Fetch all the parcels from the database
        //In production we will use custom count query for speed.
        List<Parcel> allParcels = parcelRepository.findAll();

        // Filter and Count for THIS agent only
        long depositedCount = allParcels.stream()
                .filter(p -> p.getAgent().getId() == agent.getId())
                .filter(p -> p.getStatus() == ParcelStatus.DEPOSITED)
                .count();

        long pickedUpCount = allParcels.stream()
                .filter(p -> p.getAgent().getId() == agent.getId())
                .filter(p -> p.getStatus() == ParcelStatus.PICKED_UP)
                .count();

        // Build the response

        return AgentDashboardResponse.builder()
                .shopName(agent.getShopName())
                .walletBalance(agent.getCommissionBalance())
                .totalParcelReceived((int) depositedCount)
                .totalParcelPickedUp((int) pickedUpCount)
                .build();
    }

    public boolean toggleShopStatus(String username){
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find the Agent linked to that user
        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));


        // Check if approved first
        if(agent.getStatus() != AgentStatus.ACTIVE) {
            throw new RuntimeException("Account not approved yet.");
        }

        // flip the switch
        if (agent.getShopOpen() == null) {
            agent.setShopOpen(true);
        }

        // Flip the switch
        agent.setShopOpen(!agent.getShopOpen());
        //save
        agentRepository.save(agent);
        return agent.getShopOpen();
    }

    //Helper to just check the status

    public boolean isShopOpen(Long agentId){
        return agentRepository.findById(agentId)
                .map(agent -> {
                    if (agent.getShopOpen() == null) return true;
                    return agent.getShopOpen();
                })
                .orElse(false);
    }

    public Agent updateProfile(String username, AgentUpdateRequest updateRequest){
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        //Update fields only if they are not null
        if(updateRequest.getShopName() != null && !updateRequest.getShopName().isEmpty()){
            agent.setShopName(updateRequest.getShopName());
        }

        if(updateRequest.getPhoneNumber() !=null && !updateRequest.getPhoneNumber().isEmpty()){
            agent.setPhoneNumber(updateRequest.getPhoneNumber());
        }
        if (updateRequest.getLatitude() != null && updateRequest.getLongitude() != null) {
            agent.setLatitude(updateRequest.getLatitude());
            agent.setLongitude(updateRequest.getLongitude());
        }
        if (updateRequest.getPhotoUrl() != null && !updateRequest.getPhotoUrl().isEmpty()) {
            agent.setShopPhotoUrl(updateRequest.getPhotoUrl());
        }

        return agentRepository.save(agent);
    }

    //Check account status for login Screen


    public String getAgentAccountStatus(String username){
       User user = userRepository.findByUsername(username)
               .orElseThrow(() -> new RuntimeException("User not found"));

       Optional<Agent> agent = agentRepository.findByUserId(user.getId());
       if(agent.isEmpty()){
           return "PENDING_ONBOARDING";

       }

       return agent.get().getStatus().name(); // Return UNDER_REVIEW or ACTIVE
    }

    public Map<String, Object> getAgentProfile(String username){
        User user = userRepository.findByUsername(username).orElseThrow();
        Agent agent = agentRepository.findByUserId(user.getId()).orElseThrow();

        Map<String, Object> response = new HashMap<>();
        response.put("ShopName", agent.getShopName());
        response.put("photoUrl", agent.getShopPhotoUrl());
        response.put("phoneNumber", agent.getPhoneNumber());
        return response;
    }

    public Map<String, Double> getWalletBalance(String username){
        User user = userRepository.findByUsername(username).orElseThrow();
        Agent agent = agentRepository.findByUserId(user.getId()).orElseThrow();

        Map<String, Double> response = new HashMap<>();
        response.put("balance", agent.getCommissionBalance());
        return response;
    }

    public Map<String, Long> getStockCount(String username) {
        // 1. Unwrap the User (Standard)
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. FIX: Unwrap the Agent using .orElseThrow()
        // This fixes "Cannot resolve method getId in Optional"
        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        // 3. FIX: Use '==' for comparing IDs if they are primitive longs
        // This fixes "Cannot call methods on 'long' type"
        long stock = parcelRepository.findAll().stream()
                .filter(p -> p.getAgent().getId() == agent.getId()) // Use == instead of .equals()
                .filter(p -> p.getStatus() == ParcelStatus.DEPOSITED)
                .count();

        Map<String, Long> response = new HashMap<>();
        response.put("count", stock);
        return response;
    }


    public List<NearbyAgentResponse> getNearbyAgents(double customerLat, double customerLon, double radiusKm) {

        // Call the Haversine SQL query from AgentRepository
        List<Agent> nearbyAgents = agentRepository.findNearbyActiveAgents(customerLat, customerLon, radiusKm);

        // Convert Entities to Secure DTOs
        return nearbyAgents.stream().map(agent -> NearbyAgentResponse.builder()
                .agentId(agent.getId())
                .shopName(agent.getShopName())
                .phoneNumber(agent.getPhoneNumber())
                .latitude(agent.getLatitude())
                .longitude(agent.getLongitude())
                .build()
        ).collect(Collectors.toList());
    }
}
