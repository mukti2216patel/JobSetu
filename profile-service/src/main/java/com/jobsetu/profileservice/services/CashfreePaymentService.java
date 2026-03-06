package com.jobsetu.profileservice.services;

import com.jobsetu.profileservice.config.CashfreeConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;
@Service
@RequiredArgsConstructor
public class CashfreePaymentService {

    private final WebClient webClient;
    private final CashfreeConfig cashfreeConfig;

    public Map<String, Object> createOrder(String orderId, Double amount, String customerId, String customerPhone) {

        String url = cashfreeConfig.getBaseUrl() + "/orders";

        Map<String, Object> payload = new HashMap<>();
        payload.put("order_id", orderId);
        payload.put("order_amount", amount);
        payload.put("order_currency", "INR");

        Map<String, Object> customer = new HashMap<>();
        customer.put("customer_id", customerId);
        customer.put("customer_phone", customerPhone);
        customer.put("customer_email", "23ituos098@ddu.ac.in");

        payload.put("customer_details", customer);

        payload.put("order_meta", Map.of(
                "return_url", cashfreeConfig.getReturnUrl(),
                "notify_url", cashfreeConfig.getNotifyUrl()
        ));

        return webClient.post()
                .uri(url)
                .header("x-client-id", cashfreeConfig.getClientId())
                .header("x-client-secret", cashfreeConfig.getClientSecret())
                .header("x-api-version", "2023-08-01")
                .header("Content-Type", "application/json")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
