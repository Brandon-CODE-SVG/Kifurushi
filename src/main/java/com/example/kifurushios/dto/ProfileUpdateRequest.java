package com.example.kifurushios.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class ProfileUpdateRequest {

    private String phoneNumber;
    private String email;

}
