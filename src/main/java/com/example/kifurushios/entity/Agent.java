package com.example.kifurushios.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "agents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;


    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
    private String shopName;
    private String businessPermitUrl;
    private String phoneNumber;

    private String shopPhotoUrl;
    private Double latitude;
    private Double longitude;

    private Double commissionBalance= 0.0;

    @Enumerated(EnumType.STRING)
    private AgentStatus status = AgentStatus.UNDER_REVIEW;

    private Boolean shopOpen = true; // defaut true when they login


}
