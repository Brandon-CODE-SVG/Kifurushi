package com.example.kifurushios.service;

import com.example.kifurushios.dto.WithdrawalRequest;
import com.example.kifurushios.entity.*;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.UserRepository;
import com.example.kifurushios.repository.WalletTopUpRepository;
import com.example.kifurushios.repository.WalletTransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final WalletTransactionRepository transactionRepository;
    private final MpesaService mpesaService;
    private final WalletTopUpRepository walletTopUpRepository;

    // EARN MONEY-Internally (When parcel is picked up)
    public void earnCommission(Agent agent, Double amount, String parcelRef) {
        //Record History
        WalletTransaction transaction = WalletTransaction.builder()
                .agent(agent)
                .amount(amount)
                .type(TransactionType.CREDIT)
                .description("Commission for " + parcelRef)
                .transactionRef(parcelRef)
                .timestamp(LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);

        //Update the wallet
        double current = agent.getCommissionBalance() != null ? agent.getCommissionBalance() : 0.0;
        agent.setCommissionBalance(current + amount);
        agentRepository.save(agent);
    }

    @Transactional
    public void deductFloat(Agent agent, double amountToDeduct, String trackingNumber) {

        // 1. Safety Check: Handle null balances gracefully
        double currentBalance = agent.getCommissionBalance() != null ? agent.getCommissionBalance() : 0.0;

        // 2. The Golden Rule: Do they have enough float to cover Kifurushi's 70%?
        if (currentBalance < amountToDeduct) {
            throw new RuntimeException("Insufficient float! You need KES " + (int)amountToDeduct +
                    " to release this parcel for cash. Please top up your wallet or ask the customer to pay via M-Pesa.");
        }

        // 3. The Math: Deduct the 70% admin share
        double newBalance = currentBalance - amountToDeduct;
        agent.setCommissionBalance(newBalance);

        // 4. Save the updated balance
        agentRepository.save(agent);

        // 5. Log the Transaction (Highly Recommended for DB-04)
        /**
         Transaction history = new Transaction();
         history.setAgent(agent);
         history.setAmount(-amountToDeduct); // Negative because it's a deduction
         history.setType("CASH_RELEASE_FEE");
         history.setDescription("System deducted 70% fee for Cash Release of " + trackingNumber);
         transactionRepository.save(history);
         **/

        System.out.println("Float Deducted: KES " + amountToDeduct + " removed from Agent " + agent.getId() + "'s wallet.");
    }

    public String initiateTopUp(String username, double amount, String phoneNumber){
        User user = userRepository.findByUsername(username)
                .orElseThrow(()-> new RuntimeException("User not found"));

        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(()-> new RuntimeException("Agent not found"));

        //Send the stkPush to the Agent's Phone Number
        String checkoutRequestId = mpesaService.sendStkPush(phoneNumber, amount, "TOPUP-" + agent.getId());

        // Save the pending attempt to the DB
        WalletTopUp topUp = new WalletTopUp();
        topUp.setAgent(agent);
        topUp.setAmount(amount);
        topUp.setCheckoutRequestId(checkoutRequestId);
        topUp.setStatus("PENDING");
        walletTopUpRepository.save(topUp);

        return checkoutRequestId;
    }

    @Transactional
    public void completeTopUp(String checkoutRequestId) {
        WalletTopUp topUp = walletTopUpRepository.findByCheckoutRequestId(checkoutRequestId)
                .orElseThrow(() -> new RuntimeException("Top Up request not found"));

        if ("SUCCESS".equals(topUp.getStatus()))
            return; // prevent double crediting

        // Mark as Success
        topUp.setStatus("SUCCESS");
        walletTopUpRepository.save(topUp);

        //Add money to the agent's float
        Agent agent = topUp.getAgent();
        double currentBalance = agent.getCommissionBalance() != null ? agent.getCommissionBalance() : 0.0;
        agent.setCommissionBalance(currentBalance + topUp.getAmount());
        agentRepository.save(agent);

        System.out.println("Agent Wallet Topped Up! Added KES " + topUp.getAmount() + " to Agent " + agent.getId());
    }

    // Fail the top up - Called by webhook if PIN is wrong
    public void failTopUp(String checkoutRequestId) {
        walletTopUpRepository.findByCheckoutRequestId(checkoutRequestId).ifPresent(topUp -> {
            topUp.setStatus("FAILED");
            walletTopUpRepository.save(topUp); // Now safely inside the block!
        });
    }

}