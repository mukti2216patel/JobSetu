package com.jobsetu.jobpostservice.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobBenefitsDTO {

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
