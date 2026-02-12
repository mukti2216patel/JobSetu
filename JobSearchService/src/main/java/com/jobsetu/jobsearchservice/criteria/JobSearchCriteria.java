package com.jobsetu.jobsearchservice.criteria;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
public class JobSearchCriteria {
    private String keyword;
    private List<String> tags;
    private String country;
    private String state;
    private String city;
    private String workMode;
    private String jobType;
    private Integer minExperience;
    private Double salaryMin;
    private Double salaryMax;
    private String sortBy = "createdAt";
    private String sortOrder = "DESC";
    private int page = 0;
    private int size = 10;
}
