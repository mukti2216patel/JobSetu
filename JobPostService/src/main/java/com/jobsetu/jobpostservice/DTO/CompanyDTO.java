package com.jobsetu.jobpostservice.DTO;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyDTO {

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    @NotBlank
    private String industry;

    @NotBlank
    private String companySize;

    @NotNull
    private String foundedYear;

    @Pattern(regexp = "^(https?://.*)?$")
    private String website;

    @NotBlank
    private String country;

    @NotBlank
    private String state;

    @NotBlank
    private String city;

    @NotBlank
    private String headquarterLocation;

    @NotEmpty
    private List<MultipartFile> documents;
}
