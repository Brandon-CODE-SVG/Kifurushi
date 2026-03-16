package com.example.kifurushios.repository;

import com.example.kifurushios.entity.WalletTopUp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletTopUpRepository extends JpaRepository<WalletTopUp, Long> {

    Optional<WalletTopUp> findByCheckoutRequestId(String checkoutRequestId);
}
