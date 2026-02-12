package com.jobsetu.authuserservice.DTO;

import com.jobsetu.authuserservice.entities.UserRole;
import com.jobsetu.authuserservice.entities.UserStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserDTO {

    String id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;


    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "\\+?[0-9]{7,20}", message = "Phone number must be valid with country code")
    private String phoneNumber;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Country is required")
    private String country;

    @NotBlank(message = "Phone code is required")
    @Pattern(regexp = "\\+?[0-9]{1,5}", message = "Phone code must be valid")
    private String phoneCode; // +91, +1, etc.

    private String state;
    private String city;

    @NotNull(message = "Role is required")
    private UserRole role;
}
