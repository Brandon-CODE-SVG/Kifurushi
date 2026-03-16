package com.example.kifurushios.dto;

import com.example.kifurushios.entity.ParcelSize;
import lombok.Data;

@Data
public class DepositRequest {
    private String trackingNumber; //Its Automatically generated
    private String recipientName;
    private String recipientPhone;
    private ParcelSize size;
}