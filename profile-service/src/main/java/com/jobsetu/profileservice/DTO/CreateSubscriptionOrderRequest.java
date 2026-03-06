package com.jobsetu.profileservice.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSubscriptionOrderRequest {

    @NotNull
    private Long planId;
}
