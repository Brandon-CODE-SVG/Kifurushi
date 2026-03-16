package com.example.kifurushios.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "mpesa")
public class MpesaConfig {

    private String consumerKey;
    private String consumerSecret;
    private String initiatorName;
    private String initiatorPassword;
    private String shortCode;
    private String b2cUrl;
    private String authUrl;
    private String queueTimeoutUrl;
    private String resultUrl;
    private String securityCredential;
}
