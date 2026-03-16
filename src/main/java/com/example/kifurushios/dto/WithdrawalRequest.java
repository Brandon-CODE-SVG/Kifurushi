package com.example.kifurushios.dto;

import lombok.Data;

@Data
public class WithdrawalRequest {
    private Double amount;
    private String phoneNumber; // M-Pesa number (e.g., 2547...)
}
