package com.jobsetu.adminservice.services;

import com.jobsetu.adminservice.client.AuthClient;
import com.jobsetu.adminservice.client.JobPostClient;
import com.jobsetu.adminservice.client.ProfileClient;
import com.jobsetu.adminservice.dto.DashboardStatsDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardStatsService {

    private final AuthClient authClient;
    private final JobPostClient jobClient;
    private final ProfileClient profileClient;

    public Mono<DashboardStatsDTO> getStats() {

        return Mono.zip(
                authClient.getTotalUsers(),
                jobClient.getActiveJobs(),
                profileClient.getPendingCompanies()
        ).map(tuple -> new DashboardStatsDTO(
                tuple.getT1(),
                tuple.getT2(),
                tuple.getT3()
        ));
    }
}

