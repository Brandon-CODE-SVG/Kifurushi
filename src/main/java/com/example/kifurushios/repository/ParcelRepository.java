package com.example.kifurushios.repository;

import com.example.kifurushios.entity.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {

    Optional<Parcel> findByTrackingNumber(String trackingNumber);

    List<Parcel> findByAgentIdOrderByCreatedAtDesc(Long agentId);
    Optional<Parcel> findByCheckoutRequestId(String checkoutRequestId);
}
