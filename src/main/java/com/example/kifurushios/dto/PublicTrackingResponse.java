package com.example.kifurushios.dto;

import com.example.kifurushios.entity.ParcelStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor // Required for Builder to work
@NoArgsConstructor  // Required for JSON serialization
public class PublicTrackingResponse {

    private String trackingNumber;
    private ParcelStatus status;
    private String senderName; // Optional: "From John"
    private LocalDateTime depositedAt;

    // Agent Details (So customer can find the shop)
    private String shopName;
    private String shopPhoneNumber; // From the User entity linked to Agent
    private Double shopLatitude;
    private Double shopLongitude;
    private LocalDateTime lastUpdated;
}
