package com.example.kifurushios.service;

import com.africastalking.AfricasTalking;
import com.africastalking.SmsService;
import com.africastalking.sms.Recipient;
import com.example.kifurushios.entity.NotificationLog;
import com.example.kifurushios.entity.NotificationStatus;
import com.example.kifurushios.repository.NotificationLogRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationLogRepository logRepository;

    private String USERNAME = "sandbox";
     private String API_KEY = "atsk_a54f0a939fe954bba167bc7c7265e5e4b1329de27c3c2652efeef2ad2e17fa96979fbab7";

     @PostConstruct
     public void init(){
         // wake the library up
         AfricasTalking.initialize(USERNAME, API_KEY);
     }

    public void sendSms(String phoneNumber, String message) {
        try{
            // get the sms worker
            SmsService sms = AfricasTalking.getService(AfricasTalking.SERVICE_SMS);

            //send the message
            //Enque means send in background
            List<Recipient> response = sms.send(message, new String[]{phoneNumber}, false);

            //Log the success
            System.out.println("SMS sent to: " + phoneNumber + ":" + response.get(0).status);
        }catch (IOException e){
            System.err.println("SMS Failed: " + e.getMessage());
        }
    }

}
