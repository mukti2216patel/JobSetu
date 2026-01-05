package com.jobsetu.profileservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "recruiters"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruiterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* Reference from AuthUserService */
    @Column(name = "user_id", nullable = false, unique = true, updatable = false)
    private Long userId;

    /* Reference to CompanyEntity */
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    private String designation;

    @Column(name = "work_email")
    private String workEmail;

    @Column(name = "work_phone")
    private String workPhone;

    @Column(name = "position_in_company")
    private String positionInCompany;

    @Column(name = "is_company_verified")
    private Boolean isCompanyVerified = false;
}
