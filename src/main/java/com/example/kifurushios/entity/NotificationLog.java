package com.example.kifurushios.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "notification_logs")
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long Id;

    private String phoneNumber;
    private String message;
    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    private String providerId; // The id given by Africa's talking
    private LocalDateTime timestamp;


}
