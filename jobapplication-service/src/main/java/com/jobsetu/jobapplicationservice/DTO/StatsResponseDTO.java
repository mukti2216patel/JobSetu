package com.jobsetu.jobapplicationservice.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatsResponseDTO {
    private long total;
    private double percentageChange;
}
