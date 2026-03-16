package com.example.kifurushios.controller;

import com.example.kifurushios.service.ForgotPasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    @PostMapping("/forgot-password")
    public ResponseEntity<?> sendOtp(@RequestParam String email){
        try{
            String response = forgotPasswordService.verifyEmailAndSendOtp(email);
            return ResponseEntity.ok(Map.of( "success", true, "message", response));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestParam String email, String otp){
        try{
            boolean isValid = forgotPasswordService.verifyOtp(email, otp);
            return ResponseEntity.ok(Map.of( "success", true, "message", "OTP verified"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request){
        try{
            String email = request.get("email");
            String newPassword = request.get("newPassword");
            String confirmPassword = request.get("confirmPassword");

            String response = forgotPasswordService.changePassword(
                    email, newPassword, confirmPassword
            );
            return ResponseEntity.ok(Map.of("success", true, "message", response));

        }catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
