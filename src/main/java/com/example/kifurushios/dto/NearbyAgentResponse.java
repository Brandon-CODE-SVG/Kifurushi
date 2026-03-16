package com.example.kifurushios.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NearbyAgentResponse {
    private Long agentId;
    private String shopName;
    private String phoneNumber;
    private double latitude;
    private double longitude;
}