package com.example.kifurushios.controller;

import com.example.kifurushios.dto.WithdrawalRequest;
import com.example.kifurushios.entity.Agent;
import com.example.kifurushios.entity.User;
import com.example.kifurushios.entity.WalletTransaction;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.UserRepository;
import com.example.kifurushios.repository.WalletTransactionRepository;
import com.example.kifurushios.service.MpesaService;
import com.example.kifurushios.service.WalletService;
import jakarta.transaction.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/wallet")
public class WalletController {

    private final WalletService walletService;
    private final MpesaService mpesaService;
    private final AgentRepository agentRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserRepository userRepository;


    @PostMapping("/withdraw")
    public ResponseEntity<?> withdrawalFunds(@AuthenticationPrincipal UserDetails userDetails,
                                             @RequestBody Map<String, Double> request){
        double amount = request.get("amount");
        String username = userDetails.getUsername();

        // Retrieve the Agent's profile to get their phone number
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not Found"));
        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(()-> new RuntimeException("Agent not Found"));

        // Check balance(The Guard)
        if(agent.getCommissionBalance() < amount){
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Insuffient funds. " +
                    "Your balance is KES " + agent.getCommissionBalance()));
        }

        // DEDUCT MONEY FIRST (The Safety Lock)
        //Save the new balance immediately
        double oldBalance = agent.getCommissionBalance();
        agent.setCommissionBalance(oldBalance - amount);
        agentRepository.save(agent);

        try{
            //SEND request To SAFARICOM
            // use the agent's phoneNumber from the DB
            String response = mpesaService.withdrawToAgent(agent.getPhoneNumber(), amount);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "withdrawal processed successfully",
                    "mpesaResponse", response
            ));

        }catch (Exception e){
            //Refund if failed
            // If M-pesa API fails(network error), give the money back
            agent.setCommissionBalance(oldBalance);
            agentRepository.save(agent);

            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Withdrawal failed. Money has been refunded.Error " + e.getMessage()
            ));
        }
    }


    // Get balance and History
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getWalletSummary(@AuthenticationPrincipal UserDetails userDetails){
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not Found"));

        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Agent not Found"));

        //Fetch last 20 transaction

        List<WalletTransaction> history = transactionRepository.findByAgentIdOrderByTimestampDesc(agent.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("balance", agent.getCommissionBalance());
        response.put("transaction", history);

        return ResponseEntity.ok(response);
    }


}
