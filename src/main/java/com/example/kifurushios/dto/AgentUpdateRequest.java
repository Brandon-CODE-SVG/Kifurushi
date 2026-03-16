package com.example.kifurushios.dto;

import lombok.Data;

@Data
public class AgentUpdateRequest {
    private String shopName;
    private String phoneNumber;
    private Double latitude;
    private Double longitude;
    private String photoUrl;
}
