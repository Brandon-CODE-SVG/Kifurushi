package com.example.kifurushios.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AgentDashboardResponse {

    private String shopName;
    private Double walletBalance;
    private int totalParcelReceived; // Items currently at the shop
    private int totalParcelPickedUp; // Items successfully picked up

}
