package com.jobsetu.jobpostservice.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatsResponseDTO {
    private long total;
    private double percentageChange;
}
