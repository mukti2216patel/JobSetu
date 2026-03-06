package com.jobsetu.jobapplicationservice.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private String id;

    private String email;
    private String firstName;
    private String lastName;

    private String phoneCode;
    private String phoneNumber;

    private String city;
    private String state;
    private String country;

    private UserRole role;
}
