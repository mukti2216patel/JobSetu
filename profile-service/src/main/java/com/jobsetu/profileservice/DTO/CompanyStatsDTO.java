package com.jobsetu.profileservice.DTO;

import lombok.*;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyStatsDTO {

    private Long id;
    private String name;
    private String industry;
    private Integer jobCount;
    private String logoUrl;
    private String city;
    private String state;
    private String country;
    private String verificationStatus;
    private OffsetDateTime createdAt;
}