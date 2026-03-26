package com.jobsetu.profileservice.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileStatsDTO {
    private long jobSeekerCount;
    private long recruiterCount;
    private long companyCount;
}