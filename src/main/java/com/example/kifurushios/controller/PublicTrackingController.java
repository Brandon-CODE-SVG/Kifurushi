package com.example.kifurushios.controller;

import com.example.kifurushios.dto.PublicTrackingResponse;
import com.example.kifurushios.dto.ReportRequest;
import com.example.kifurushios.entity.Parcel;
import com.example.kifurushios.entity.ParcelReport;
import com.example.kifurushios.repository.ParcelReportRepository;
import com.example.kifurushios.repository.ParcelRepository;
import com.example.kifurushios.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicTrackingController {

    private final CustomerService customerService;
    private final ParcelRepository parcelRepository;
    private final ParcelReportRepository parcelReportRepository;

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<?> trackParcel(@PathVariable String trackingNumber) {
        // 1. Find the parcel
        Optional<Parcel> parcelOpt = parcelRepository.findByTrackingNumber(trackingNumber);

        if (parcelOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Parcel not found");
        }

        Parcel parcel = parcelOpt.get();

        // 2. Safely extract Agent data to prevent crashes!
        String shopName = "Main Hub";
        String shopPhone = "N/A";
        Double lat = 0.0;
        Double lng = 0.0;

        if (parcel.getAgent() != null) {
            shopName = parcel.getAgent().getShopName();
            shopPhone = parcel.getAgent().getPhoneNumber();
            lat = parcel.getAgent().getLatitude();
            lng = parcel.getAgent().getLongitude();
        }

        // 3. Build the response
        PublicTrackingResponse response = PublicTrackingResponse.builder()
                .trackingNumber(parcel.getTrackingNumber())
                .status(parcel.getStatus())
                .senderName("Unknown") // fetch from User if needed
                .depositedAt(parcel.getCreatedAt())
                .lastUpdated(parcel.getCreatedAt())
                .shopName(shopName)
                .shopPhoneNumber(shopPhone)
                .shopLatitude(lat)
                .shopLongitude(lng)
                .build();

        return ResponseEntity.ok(response);
    }


    @PostMapping("/report")
    public ResponseEntity<?> reportIssue(@RequestBody ReportRequest reportRequest){

        System.out.println("INCOMING REPORT - Tracking Number: " + reportRequest.getTrackingNumber());

        // 1. Look up the parcel to find the assigned shop
        Optional<Parcel> parcelOpt = parcelRepository.findByTrackingNumber(reportRequest.getTrackingNumber());
        String shopName = "Unknown Shop";

        if (parcelOpt.isPresent()) {
            System.out.println("Parcel found in DB!");
            if (parcelOpt.get().getAgent() != null) {
                shopName = parcelOpt.get().getAgent().getShopName();
                System.out.println("Agent found! Shop Name is: " + shopName);
            } else {
                System.out.println("WARNING: Parcel found, but it has NO Agent attached.");
            }
        } else {
            System.out.println("WARNING: Parcel NOT found in DB. Check tracking number.");
        }

        // 2. Create the report with the shop name included
        ParcelReport report = ParcelReport.builder()
                .trackingNummber(reportRequest.getTrackingNumber())
                .reason(reportRequest.getReason())
                .details(reportRequest.getDetails())
                .shopName(shopName)
                .timestamp(LocalDateTime.now())
                .build();

        parcelReportRepository.save(report);
        System.out.println("Report successfully saved to DB!");

        return ResponseEntity.ok("Report received. We will investigate.");
    }

}