package com.jobsetu.jobpostservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_benefits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobBenefitsEntity {

    @Id
    private Long jobId;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "job_id")
    private JobPostEntity jobPost;

    private Boolean healthInsurance;
    private Boolean workFromHome;
    private Boolean paidTimeOff;
    private Boolean paidSickLeave;
    private Boolean providentFund;
    private Boolean internetReimbursement;
    private Boolean lifeInsurance;
    private Boolean foodProvided;
    private Boolean cellPhoneReimbursement;
    private Boolean flexibleSchedule;
}
