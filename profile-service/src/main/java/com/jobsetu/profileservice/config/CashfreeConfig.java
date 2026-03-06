package com.jobsetu.profileservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "cashfree")
@Data
public class CashfreeConfig {
    private String clientId;
    private String clientSecret;
    private String baseUrl;
    private String returnUrl;
    private String notifyUrl;
}
