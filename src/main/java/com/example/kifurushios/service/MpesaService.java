package com.example.kifurushios.service;

import com.example.kifurushios.config.MpesaConfig;
import com.example.kifurushios.entity.Parcel;
import com.example.kifurushios.repository.ParcelRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MpesaService {

    private final MpesaConfig mpesaConfig;
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ParcelRepository parcelRepository;
    @Value("${mpesa.stk-shortcode}")
    private String stkShortcode;

    @Value("${mpesa.stk-passkey}")
    private String stkPasskey;

    @Value("${mpesa.callback-url}")
    private String callBackUrl;

    // 1. Authenticate (Robust Version)
    private String getAccessToken() throws IOException {

        // CHECK 1: Ensure Config is Loaded
        if (mpesaConfig.getAuthUrl() == null || mpesaConfig.getConsumerKey() == null) {
            throw new RuntimeException("CRITICAL: M-Pesa Config is missing. Check application.properties");
        }

        // CHECK 2: Clean Keys (Remove accidental spaces)
        String appKey = mpesaConfig.getConsumerKey().trim();
        String appSecret = mpesaConfig.getConsumerSecret().trim();

        String auth = appKey + ":" + appSecret;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

        Request request = new Request.Builder()
                .url(mpesaConfig.getAuthUrl())
                .get()
                .addHeader("Authorization", "Basic " + encodedAuth)
                .addHeader("Cache-Control", "no-cache")
                .build();

        Response response = client.newCall(request).execute();

        // READ BODY ONCE (Streams can only be read once)
        String responseBody = response.body() != null ? response.body().string() : "{}";

        if (!response.isSuccessful()) {
            // PRINT THE ERROR so we know why it failed
            System.err.println("M-PESA TOKEN FAILED: " + response.code());
            System.err.println("SAFARICOM SAYS: " + responseBody);
            throw new IOException("Failed to get token. Code: " + response.code() + " Error: " + responseBody);
        }

        Map<String, Object> json = objectMapper.readValue(responseBody, Map.class);
        return (String) json.get("access_token");
    }

    //Perform B2C Withdrawal
    public String withdrawToAgent(String phoneNumber, double amount) {
        try {

            //Auto fix phoneNumber format
            if(phoneNumber.startsWith("0")){
                phoneNumber = "254" + phoneNumber.substring(1);

            }else if (phoneNumber.startsWith("+")){
                phoneNumber = phoneNumber.substring(1);
            }
            // Check B2C URL before starting
            if (mpesaConfig.getB2cUrl() == null) {
                throw new RuntimeException("CRITICAL: mpesa.b2c-url is missing!");
            }

            String token = getAccessToken();

            // Payload Construction
            Map<String, Object> payload = new HashMap<>();
            payload.put("InitiatorName", mpesaConfig.getInitiatorName());
            payload.put("SecurityCredential", mpesaConfig.getSecurityCredential());
            payload.put("CommandID", "BusinessPayment");
            payload.put("Amount", (int) amount);
            payload.put("PartyA", mpesaConfig.getShortCode());
            payload.put("PartyB", phoneNumber);
            payload.put("Remarks", "Kifurushi Withdrawal");
            payload.put("QueueTimeOutURL", mpesaConfig.getQueueTimeoutUrl());
            payload.put("ResultURL", mpesaConfig.getResultUrl());
            payload.put("Occasion", "Commission");

            String jsonPayload = objectMapper.writeValueAsString(payload);

            Request request = new Request.Builder()
                    .url(mpesaConfig.getB2cUrl())
                    .post(RequestBody.create(MediaType.parse("application/json"), jsonPayload))
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            Response response = client.newCall(request).execute();
            String responseBody = response.body().string();

            System.out.println("M-Pesa B2C Response: " + responseBody);

            //Checking if Safaricom said NO
            //If the response contains ErrorCode, it failed!
            if(responseBody.contains("errorCode")){
                throw new IOException("M-Pesa Rejected: " + responseBody);
            }

            return responseBody;

        } catch (Exception e) {
            // Print the full error to console so we can see it
            e.printStackTrace();
            throw new RuntimeException("Withdrawal Failed: " + e.getMessage());
        }
    }

    public String sendStkPush(String phoneNumber, double amount, String accountReference){
        try{
            String token =  getAccessToken();


            String formattedPhone = formatPhoneNumber(phoneNumber);

            //Generate Timestamp and Password
            String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
            String passwordData = stkShortcode + stkPasskey + timestamp;
            String password = Base64.getEncoder().encodeToString(passwordData.getBytes());

            // Build the payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("BusinessShortCode", stkShortcode);
            payload.put("Password", password);
            payload.put("Timestamp", timestamp);
            payload.put("TransactionType", "CustomerPayBillOnline");
            payload.put("Amount", (int)amount); // Safaricom expects whole number
            payload.put("PartyA", formattedPhone); // the customer paying
            payload.put("PartyB", stkShortcode); // The business receiving
            payload.put("PhoneNumber", formattedPhone);
            payload.put("CallBackURL", callBackUrl);
            payload.put("AccountReference", accountReference); //
            payload.put("TransactionDesc", "Parcel Pickup payment");


            //Send the request to Safaricom
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            String url ="https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest";

            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            //Extract the ID and save it to the DB
            ObjectMapper mapper = new ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(response.getBody());
            String checkoutRequestId = jsonNode.get("CheckoutRequestID").asText();


            System.out.println("Extracted ID: " + checkoutRequestId);
            return checkoutRequestId;


        }catch(Exception e){
            throw new RuntimeException("Failed to initiate STK Push Request: " + e.getMessage());
        }
    }

    private String formatPhoneNumber(String phone) {
        if (phone.startsWith("0")) {
            return "254" + phone.substring(1);
        } else if (phone.startsWith("+254")) {
            return phone.substring(1);
        }
        return phone; // Assume it's already 254...
    }

    
}
