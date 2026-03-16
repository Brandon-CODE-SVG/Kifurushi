package com.example.kifurushios.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity

public class WalletTopUp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Agent agent;
    private double amount;
    private String checkoutRequestId;
    private String status;
    private LocalDate createdAt = LocalDate.now();

}
