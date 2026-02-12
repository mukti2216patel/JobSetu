package com.jobsetu.profileservice.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class ApplyCheckResponse {
    private boolean canApply;
    private List<String> missingFields;
}
