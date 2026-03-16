package com.example.kifurushios.service;

import com.example.kifurushios.dto.DepositRequest;
import com.example.kifurushios.dto.ParcelResponse;
import com.example.kifurushios.dto.PickupRequest;
import com.example.kifurushios.entity.*;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.ParcelRepository;
import com.example.kifurushios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParcelService {

    private final ParcelRepository parcelRepository;
    private final AgentRepository agentRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;
    private final NotificationService notificationService;

    //The split Ratio
    private static final double AGENT_COMMISSION_RATE = 0.30;


    public Parcel depositParcel(String username, DepositRequest depositRequest) {
        // Find Agent
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        //check if the shop is opened
        if (agent.getShopOpen() == null || !agent.getShopOpen()) {
            throw new RuntimeException("Operation blocked: Your shop is marked as CLOSED. Please go online first.");
        }

        //Determine the size and price of the parcel

        ParcelSize selectedSize = depositRequest.getSize() != null ? depositRequest.getSize() : ParcelSize.MEDIUM;
        double calculatedPrice = 0.0;

        switch (selectedSize) {
            case SMALL:
                calculatedPrice = 100.0; // Phone, Keys, Envelope
                break;
            case MEDIUM:
                calculatedPrice = 200.0; // Shoe Box, Laptop
                break;
            case LARGE:
                calculatedPrice = 400.0; // Microwave, Sack of Rice
                break;
            default:
                calculatedPrice = 200.0;
        }


        // Generate a 4 digit PIN

        String trackingNumber = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String pin = String.format("%04d", new Random().nextInt(10000));

        // Save parcel

        Parcel parcel = Parcel.builder()
                .trackingNumber(trackingNumber)
                .recipientName(depositRequest.getRecipientName())
                .recipientPhone(depositRequest.getRecipientPhone())
                .pickUpPin(pin)
                .status(ParcelStatus.DEPOSITED)
                .agent(agent)
                .createdAt(LocalDateTime.now())
                .size(selectedSize)
                .price(calculatedPrice)
                .build();

        parcelRepository.save(parcel);

        // Send the SMS to the customer once the deposit is made.

        String smsMessage = "Your parcel (" + trackingNumber + ") " +
                " is ready at " + agent.getShopName() + ". " +
                "PIN: " + pin + ". " +
                "Track/View Shop Location here: http://kifurushi.co.ke/track/" + trackingNumber;

        notificationService.sendSms(depositRequest.getRecipientPhone(), smsMessage);

        return parcel;
    }

    // PICKUP-> Customer-Agent(Calculate the commission here)

    public ParcelResponse pickupParcelWithCash(String username, PickupRequest pickupRequest) {
        Parcel parcel = verifyParcelAndPin(pickupRequest.getTrackingNumber(), pickupRequest.getPickupPin());

        double finalPrice = parcel.getPrice();
        double adminShare = finalPrice * 0.70; // 70% goes to Kifurushi

        // If they don't have enough float, this method should throw an exception!
        walletService.deductFloat(parcel.getAgent(), adminShare, parcel.getTrackingNumber());

        // 2. Mark as Picked Up
        finalizePickup(parcel);

        return ParcelResponse.builder()
                .trackingNumber(parcel.getTrackingNumber())
                .status(parcel.getStatus())
                .message("Cash Pickup Successful. You collected KES " + (int)finalPrice + ". Float deducted.")
                .build();
    }

    // The M-Pesa Pickup (Safaricom Webhook calls this)
    public void pickupParcelWithMpesaWebhook(String trackingNumber) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Parcel not found"));

        if (parcel.getStatus() == ParcelStatus.PICKED_UP) return; // Prevent double processing

        double finalPrice = parcel.getPrice();
        double agentCommission = finalPrice * 0.30; // 30% goes to Agent

        // 1. ADD the 30% commission to the Agent's Wallet
        walletService.earnCommission(parcel.getAgent(), agentCommission, trackingNumber);

        // 2. Mark as Picked Up
        finalizePickup(parcel);
    }

    private Parcel verifyParcelAndPin(String trackingNumber, String pin) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Parcel not found"));

        if (!parcel.getPickUpPin().equals(pin)) {
            throw new RuntimeException("Invalid PIN! Pickup denied");
        }
        if (parcel.getStatus() == ParcelStatus.PICKED_UP) {
            throw new RuntimeException("Parcel was already PICKED_UP");
        }
        return parcel;
    }

    private void finalizePickup(Parcel parcel) {
        parcel.setStatus(ParcelStatus.PICKED_UP);
        parcel.setPickedUpAt(LocalDateTime.now());
        parcelRepository.save(parcel);
    }


    public List<ParcelResponse> getAgentHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Agent agent = agentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        //Fetch all the parcels
        List<Parcel> parcels = parcelRepository.findByAgentIdOrderByCreatedAtDesc(agent.getId());
        return parcels.stream().map(parcel -> ParcelResponse.builder()
                .trackingNumber(parcel.getTrackingNumber())
                .recipientName(parcel.getRecipientName())
                .status(parcel.getStatus())
                .pickupPin(parcel.getPickUpPin())
                .timestamp(parcel.getCreatedAt())
                .message("Price: " + parcel.getPrice())
                .build()
        ).collect(Collectors.toList());
    }
}