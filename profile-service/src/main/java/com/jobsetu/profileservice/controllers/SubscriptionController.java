package com.jobsetu.profileservice.controllers;

import com.jobsetu.profileservice.DTO.CreateSubscriptionOrderRequest;
import com.jobsetu.profileservice.DTO.CreateSubscriptionOrderResponse;
import com.jobsetu.profileservice.services.CashfreePaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile/payment")
@RequiredArgsConstructor
public class SubscriptionController {

    private final CashfreePaymentService cashfreePaymentService;

    @PostMapping("/create-order")
    public CreateSubscriptionOrderResponse createOrder(@Valid @RequestBody CreateSubscriptionOrderRequest request) {

        // For now hardcoded (later from DB plan table)
        Double amount = 199.0;

        String orderId = "ORDER_" + UUID.randomUUID();

        String customerId = "USER_101";
        String customerPhone = "9999999999";

        Map<String, Object> cashfreeResponse =
                cashfreePaymentService.createOrder(orderId, amount, customerId, customerPhone);

        String paymentSessionId = (String) cashfreeResponse.get("payment_session_id");

        return new CreateSubscriptionOrderResponse(orderId, paymentSessionId);
    }

    @PostMapping("/webhook")
    public String cashfreeWebhook(@RequestBody Map<String, Object> payload) {

        System.out.println("====== CASHFREE WEBHOOK RECEIVED ======");
        System.out.println(payload);
        return "OK";
    }

}
