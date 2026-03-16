package com.example.kifurushios.service;

import com.example.kifurushios.dto.PublicTrackingResponse;
import com.example.kifurushios.entity.Agent;
import com.example.kifurushios.entity.Parcel;
import com.example.kifurushios.repository.ParcelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final ParcelRepository parcelRepository;

    public PublicTrackingResponse trackParcel(String trackingNumber){
        //find the parcel
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber).
                orElseThrow(()-> new RuntimeException("Tracking Number not found"));

        Agent agent = parcel.getAgent();
        //Assuming the agent is linked to user who has a phone number
        //If agent does have a phone number we get it directly from the user
        String agentPhone = agent.getUser().getPhoneNumber();

        return PublicTrackingResponse.builder()
                .trackingNumber(parcel.getTrackingNumber())
                .status(parcel.getStatus())
                .senderName("Kifurushi User")
                .depositedAt(parcel.getCreatedAt())
                .shopName(parcel.getAgent().getShopName())
                .shopPhoneNumber(agentPhone)
                .shopLatitude(agent.getLatitude())
                .shopLongitude(agent.getLongitude())
                .build();

    }
}
