package com.example.kifurushios.controller;

import com.example.kifurushios.entity.Agent;
import com.example.kifurushios.entity.Parcel;
import com.example.kifurushios.entity.ParcelStatus;
import com.example.kifurushios.entity.WalletTopUp;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.ParcelRepository;
import com.example.kifurushios.repository.WalletTopUpRepository;
import com.example.kifurushios.service.MpesaService;
import com.example.kifurushios.service.ParcelService;
import com.example.kifurushios.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {


    private final ParcelService parcelService;
    private final ParcelRepository parcelRepository;
    private final MpesaService mpesaService;
    private final WalletService walletService;
    private final WalletTopUpRepository walletTopUpRepository;

    // The endpoint that safaricom call automatically
    @PostMapping("/webhook")
    public ResponseEntity<String> handleMpesaCallback(@RequestBody Map<String, Object> callbackData) {
        try {
            Map<String, Object> body = (Map<String, Object>) callbackData.get("Body");
            Map<String, Object> stkCallback = (Map<String, Object>) body.get("stkCallback");

            int resultCode = (int) stkCallback.get("ResultCode");
            String checkoutRequestID = (String) stkCallback.get("CheckoutRequestID");

            if (resultCode == 0) {
                // --- SUCCESSFUL PAYMENT ROUTING ---
                System.out.println("Payment Success for Request: " + checkoutRequestID);

                Optional<Parcel> parcelOpt = parcelRepository.findByCheckoutRequestId(checkoutRequestID);
                Optional<WalletTopUp> topUpOpt = walletTopUpRepository.findByCheckoutRequestId(checkoutRequestID);

                if (parcelOpt.isPresent()) {
                    // It was a Customer paying for a Parcel!
                    parcelService.pickupParcelWithMpesaWebhook(parcelOpt.get().getTrackingNumber());
                } else if (topUpOpt.isPresent()) {
                    // It was an Agent topping up their float!
                    walletService.completeTopUp(checkoutRequestID);
                } else {
                    System.err.println("Orphaned payment detected! No Parcel or TopUp found for ID: " + checkoutRequestID);
                }
            } else {
                // --- FAILED PAYMENT ROUTING ---
                String desc = (String) stkCallback.get("ResultDesc");
                System.out.println("Payment Failed (" + checkoutRequestID + "): " + desc);

                // If it was a top-up, mark it as failed in the DB
                walletService.failTopUp(checkoutRequestID);
            }

            return ResponseEntity.ok("Success");
        } catch (Exception e) {
            System.err.println("Webhook parsing error: " + e.getMessage());
            return ResponseEntity.ok("Acknowledged with internal errors");
        }
    }


    // The temporary test endpoint

    @GetMapping("/test-stk")
    public ResponseEntity<String> testStkPush(@RequestParam String phoneNumber) {

        try{
            String response = mpesaService.sendStkPush(phoneNumber, 1.0, "TRK-TEST-999");
            return ResponseEntity.ok("STK Push triggered! check your phone. \nSafaricom Response: " + response);
        }catch (Exception e){
             return ResponseEntity.badRequest().body("Test failed: " + e.getMessage());
        }

    }
}
