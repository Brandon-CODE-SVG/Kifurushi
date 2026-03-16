package com.example.kifurushios.service;

import com.example.kifurushios.entity.User;
import com.example.kifurushios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ForgotPasswordService {

     private final UserRepository userRepository;
     private final EmailService emailService;
     private final PasswordEncoder passwordEncoder;

     // Generate the OTP and send email it

    public String verifyEmailAndSendOtp(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        //Generate 4 digit OTP
        String otp = String.format("%04d", new Random().nextInt(10000));
        //Save to DB
        user.setOtp(otp);
        user.setOtpGeneratedTime(LocalDateTime.now());
        userRepository.save(user);

        //Send Email
        emailService.sendEmailOtp(email, otp);

        return "OTP sent to email";

    }

    //Verify the OTP
    public boolean verifyOtp(String email, String otp){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        if(user.getOtp() == null || !user.getOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }

        //Check expiry 5 minutes

        if(user.getOtpGeneratedTime().plusMinutes(5).isBefore(LocalDateTime.now())){
            throw new RuntimeException("OTP expired");
        }

        return true;
    }

    //Reset Password

    public String changePassword(String email, String newPassword, String confirmPassword){

        if(!newPassword.equals(confirmPassword)){
            throw new RuntimeException("Password do not Match");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setOtp(null);
        userRepository.save(user);

        return "Password changed successfully";
    }
}
