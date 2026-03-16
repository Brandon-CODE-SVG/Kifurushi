package com.example.kifurushios.dto;

import lombok.Data;

@Data
public class AgentOnboardingRequest {

    private String shopName;
    private String businessPermitUrl;
    private Double latitude;
    private Double longitude;

}
