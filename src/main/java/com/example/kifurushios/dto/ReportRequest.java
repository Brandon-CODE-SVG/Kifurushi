package com.example.kifurushios.dto;

import lombok.Data;

@Data

public class ReportRequest {

    private String trackingNumber;
    private String reason;
    private String details;
}
