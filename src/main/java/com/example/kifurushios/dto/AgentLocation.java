package com.example.kifurushios.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AgentLocation {
    private String name;
    private Double latitude;
    private Double longitude;
    private String status; // Active
}
