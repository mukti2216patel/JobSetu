package com.jobsetu.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsDTO {
    private StatsResponseDTO users;
    private StatsResponseDTO activeJobs;
    private StatsResponseDTO pendingCompanies;
    private StatsResponseDTO totalApplications;
}

