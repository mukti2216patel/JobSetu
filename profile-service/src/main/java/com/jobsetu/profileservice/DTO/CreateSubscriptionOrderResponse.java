package com.jobsetu.profileservice.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateSubscriptionOrderResponse {
    private String orderId;
    private String paymentSessionId;
}
