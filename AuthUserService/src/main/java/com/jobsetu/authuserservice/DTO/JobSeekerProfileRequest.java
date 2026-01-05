package com.jobsetu.authuserservice.DTO;

import lombok.Data;

@Data
public class JobSeekerProfileRequest {
    private String userId;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String countryCode;
}