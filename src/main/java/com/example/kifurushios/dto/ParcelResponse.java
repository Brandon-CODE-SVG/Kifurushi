package com.example.kifurushios.dto;

import com.example.kifurushios.entity.ParcelStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ParcelResponse {
    private String trackingNumber;
    private String recipientName;
    private ParcelStatus status;
    private String pickupPin; // We show this only during deposit so the Agent can tell the customer
    private LocalDateTime timestamp;
    private String message;

}
