package com.jobsetu.profileservice.DTO;

import com.jobsetu.profileservice.entities.CompanyEntity;
import com.jobsetu.profileservice.entities.CompanyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterDTO {
    private Long id;
    private String designation;
    private String workEmail;
    private String workPhone;
    private String positionInCompany;
    private String firstName;
    private String lastName;

    private String companyName;
    private String companyDescription;
    private String companyIndustry;
    private String companySize;
    private String companyWebsite;
    private String companyLogoUrl;
    private String companyBannerUrl;
    private String companyCountry;
    private String companyFoundedYear;
    private String companyState;
    private String companyCity;
}
