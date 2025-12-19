package com.jobsetu.authuserservice.DTO;

import jakarta.validation.constraints.*;

public class UserDTO {

    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "\\+?[0-9]{7,20}", message = "Phone number must be valid with country code")
    private String phone;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ACTIVE|BLOCKED|SUSPENDED", message = "Status must be ACTIVE, BLOCKED, or SUSPENDED")
    private String status;
}
