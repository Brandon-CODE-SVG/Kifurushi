package com.example.kifurushios.controller;

import com.example.kifurushios.dto.ProfileUpdateRequest;
import com.example.kifurushios.entity.User;
import com.example.kifurushios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/courier")
public class CourierController {

    private final UserRepository userRepository;

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequest profileUpdateRequest, Principal principal) {
        String currentUsername = principal.getName();

        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(()-> new RuntimeException("User not found"));

        //Update their details
        user.setPhoneNumber(profileUpdateRequest.getPhoneNumber());
        user.setEmail(profileUpdateRequest.getEmail());
        userRepository.save(user);

        //To tell flutter it was a success
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile Updated Successfully!"
        ));
    }
}
