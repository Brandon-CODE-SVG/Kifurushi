package com.example.kifurushios.dto;

import lombok.Data;

@Data
public class PickupRequest {
    private String trackingNumber;
    private String pickupPin; // The customer must provide this!
}