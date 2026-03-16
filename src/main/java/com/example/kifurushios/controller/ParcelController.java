package com.example.kifurushios.controller;

import com.example.kifurushios.dto.DepositRequest;
import com.example.kifurushios.dto.ParcelResponse;
import com.example.kifurushios.dto.PickupRequest;
import com.example.kifurushios.entity.Parcel;
import com.example.kifurushios.repository.ParcelRepository;
import com.example.kifurushios.service.MpesaService;
import com.example.kifurushios.service.ParcelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {

    private final ParcelService parcelService;
    private final ParcelRepository parcelRepository;
    private final MpesaService mpesaService;


    @PostMapping("/deposit")
    public ResponseEntity<Parcel> deposit(@RequestBody DepositRequest depositRequest,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(parcelService.depositParcel(userDetails.getUsername(), depositRequest));
    }

    @PostMapping("/pickup/cash")
    public ResponseEntity<ParcelResponse> pickupWithCash(@RequestBody PickupRequest pickupRequest,
                                                         @AuthenticationPrincipal UserDetails userDetails) {
        try {
            ParcelResponse response = parcelService.pickupParcelWithCash(userDetails.getUsername(), pickupRequest);
            return ResponseEntity.ok(response);
        }catch(Exception e){
            ParcelResponse errorResponse = ParcelResponse.builder()
                    .message(e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body((errorResponse));
        }
    }

    @PostMapping("/pickup/mpesa/initiate")
    public ResponseEntity<?> initiateMpesaPickUp(@RequestBody PickupRequest pickupRequest){
        //Find the parcel to get the customer's phone number and price.
        try {
            Parcel parcel = parcelRepository.findByTrackingNumber(pickupRequest.getTrackingNumber())
                    .orElseThrow(() -> new RuntimeException("parcel not found"));

            //verify the Pin first before asking for money
            if (!parcel.getPickUpPin().equals(pickupRequest.getPickupPin())) {
                throw new RuntimeException("Invalid pick up pin! Payment initiation denied.");
            }

            // Trigger the Stk push to customer's phone
            String checkoutRequestId = mpesaService.sendStkPush(
                    parcel.getRecipientPhone(),
                    parcel.getPrice(),
                    parcel.getTrackingNumber()
            );

            //Save the Id to parcel in DB
            parcel.setCheckoutRequestId(checkoutRequestId);
            parcelRepository.save(parcel);

            return ResponseEntity.ok(Map.of(
                    "success", "true",
                    "message", "M-Pesa prompt sent to customer successfully. Waiting for payment...",
                    "checkoutRequestId", checkoutRequestId
            ));
        }catch(Exception e){
            //Catch invalid PINS or Safaricom network errors
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }


    @GetMapping("/history")
    public ResponseEntity<List<ParcelResponse>> getHistory(@AuthenticationPrincipal UserDetails userDetails){

        String username = (userDetails != null) ? userDetails.getUsername() : "mama_njoro";
        return ResponseEntity.ok(parcelService.getAgentHistory(username));
    }
}

