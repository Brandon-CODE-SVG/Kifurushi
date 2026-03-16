package com.example.kifurushios.dto;

import lombok.Data;

@Data
public class MpesaCallbackDTO {

    // This is a simplified view of the Daraja JSON payload
    private String MerchantRequestID;
    private String CheckoutRequestID;
    private int ResultCode;
    private String ResultDesc;
}
