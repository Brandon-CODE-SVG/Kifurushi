package com.example.kifurushios.controller;

import com.example.kifurushios.dto.AgentDashboardResponse;
import com.example.kifurushios.dto.AgentOnboardingRequest;
import com.example.kifurushios.dto.AgentUpdateRequest;
import com.example.kifurushios.dto.NearbyAgentResponse;
import com.example.kifurushios.entity.Agent;
import com.example.kifurushios.entity.User;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.UserRepository;
import com.example.kifurushios.service.AgentService;
import com.example.kifurushios.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;
    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final WalletService walletService;

    @PostMapping("/onboard")
    public ResponseEntity<String> onboardAgent(
            @RequestBody AgentOnboardingRequest request,
            @AuthenticationPrincipal UserDetails userDetails // <--- MAGIC!
    ) {
        // userDetails contains the info of the person who sent the Token
        String response = agentService.onboardAgent(userDetails.getUsername(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard")

    public ResponseEntity<AgentDashboardResponse> getAgentStats(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(agentService.getAgentStats(userDetails.getUsername()));
    }

    @PatchMapping("/status")
    public ResponseEntity<?> toggleStatus(Authentication authentication) {

        try {
            String username = authentication.getName();

            boolean newStatus = agentService.toggleShopStatus(username);


            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "isOpen", newStatus,
                    "message", newStatus ? "You are now ONLINE 🟢" : "You are now OFFLINE 🔴"
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    @GetMapping("/status")
    public ResponseEntity<?> getStatus(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).get();
        Agent agent = agentRepository.findByUserId(user.getId()).get();
        return ResponseEntity.ok(Map.of("shopOpen", agent.getShopOpen()));
    }

    @PatchMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                           @RequestBody AgentUpdateRequest updateRequest){
        try{
            Agent updatedAgent = agentService.updateProfile(userDetails.getUsername(), updateRequest);
            return ResponseEntity.ok(Map.of(
                    "Success", true,
                    "message", "Profile updated successfully",
                    "shopName", updatedAgent.getShopName()
            ));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }

    }
    
    //App calls this to decide: Onboarding vs Waiting room vs Dashboard

    @GetMapping("/account-status")
    public ResponseEntity<?> getAccountStatus(@AuthenticationPrincipal UserDetails userDetails){
        String status = agentService.getAgentAccountStatus(userDetails.getUsername());
        return ResponseEntity.ok(Collections.singletonMap("status", status));
    }


    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getAgentProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(agentService.getAgentProfile(userDetails.getUsername()));
    }

    @GetMapping("/wallet")
    public ResponseEntity<Map<String, Double>> getWallet(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(agentService.getWalletBalance(userDetails.getUsername()));
    }

    @GetMapping("/parcels/stock")
    public ResponseEntity<Map<String, Long>> getStockCount(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(agentService.getStockCount(userDetails.getUsername()));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<NearbyAgentResponse>> getNearbyAgents(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "5.0") double radius) {
        return ResponseEntity.ok(agentService.getNearbyAgents(lat, lon, radius));
    }

    @PostMapping("/wallet/topup")

    public ResponseEntity<?> topUpWallet(@RequestBody Map<String, String> requestData,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        try {
            //Extract phone and amount from the Flutter request
            double amount = Double.parseDouble(requestData.get("amount").toString());
            String phoneNumber = requestData.get("phoneNumber");

            String checkoutRequestId = walletService.initiateTopUp(userDetails.getUsername(), amount, phoneNumber);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "STK Push sent! Please enter your PIN.",
                    "checkoutRequestId", checkoutRequestId
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }

    }
}