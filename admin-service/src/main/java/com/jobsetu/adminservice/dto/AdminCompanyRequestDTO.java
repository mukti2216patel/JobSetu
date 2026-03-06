package com.jobsetu.adminservice.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminCompanyRequestDTO {

    private Long id;

    private Long companyId;

    private String name;

    private String email;

    private String industry;

    private String companySize;

    private String city;

    private String state;

    private String country;

    private String website;

    private String registrationDocUrl;

    private String taxDocUrl;

    private String addressProofUrl;

    private String status;

    private LocalDateTime createdAt;
}