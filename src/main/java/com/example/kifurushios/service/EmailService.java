package com.example.kifurushios.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    public void sendEmailOtp(String toEmail, String otp){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Kifurushi Password Reset OTP");
        message.setText("Your OTP for password reset is  " + otp + "\nThis OTP expires in 5 minutes");

        javaMailSender.send(message);
    }

}
