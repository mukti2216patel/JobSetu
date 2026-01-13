package com.jobsetu.profileservice.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WorkDetailDTO {

    @NotBlank(message = "Designation is required")
    @Size(min = 2, max = 100, message = "Designation must be between 2 and 100 characters")
    private String designation;

    @NotBlank(message = "Position in company is required")
    @Size(min = 2, max = 100, message = "Position must be between 2 and 100 characters")
    private String positionInCompany;

    @NotBlank(message = "Work email is required")
    @Email(message = "Work email must be a valid email address")
    private String workEmail;

    @NotBlank(message = "Work phone is required")
    @Pattern(
            regexp = "^[+]?\\d{7,15}$",
            message = "Work phone must be a valid phone number"
    )
    private String workPhone;
}