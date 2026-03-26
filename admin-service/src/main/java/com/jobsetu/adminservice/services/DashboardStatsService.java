package com.jobsetu.adminservice.services;

import com.jobsetu.adminservice.client.*;
import com.jobsetu.adminservice.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardStatsService {

    private final AuthClient authClient;
    private final JobPostClient jobPostClient;
    private final ProfileClient profileClient;
    private final JobApplicationClient jobApplicationClient;
    private final AuditClient auditClient;

    public Mono<List<JobDTO>> getTopJobs() {
        return jobPostClient.getTopJobs();
    }

    public Mono<List<CompanyStatsDTO>> getTopCompanies() {
        return profileClient.getTopCompanies();
    }

    public Mono<List<UserDTO>> getRecentUsers() {
        return authClient.getRecentUsers();
    }

    public Mono<Void> deleteUser(Long userId) {
        return authClient.deleteUser(userId);
    }

    public Mono<DashboardStatsDTO> getStats() {

        return Mono.zip(
                authClient.getTotalUsers(),
                jobPostClient.getActiveJobs(),
                profileClient.getPendingCompanies(),
                jobApplicationClient.getTotalApplications()
        ).map(tuple -> new DashboardStatsDTO(
                tuple.getT1(),
                tuple.getT2(),
                tuple.getT3(),
                tuple.getT4()
        ));
    }

    public Mono<List<ActivityDTO>> getWeeklyActivity() {

        return Mono.zip(
                jobPostClient.getWeeklyJobs(),
                jobApplicationClient.getWeeklyApplications()
        ).map(tuple -> {

            Map<String, Long> jobCount = groupByDay(tuple.getT1());
            Map<String, Long> appCount = groupByDay(tuple.getT2());

            List<String> days = List.of("Mon","Tue","Wed","Thu","Fri","Sat","Sun");

            return days.stream()
                    .map(day -> new ActivityDTO(
                            day,
                            jobCount.getOrDefault(day, 0L),
                            appCount.getOrDefault(day, 0L)
                    ))
                    .toList();
        });
    }

    private Map<String, Long> groupByDay(List<LocalDateTime> dates) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE");

        return dates.stream()
                .filter(date -> date != null)
                .collect(Collectors.groupingBy(
                        date -> date.format(formatter),
                        Collectors.counting()
                ));
    }

    public Mono<ProfileStatsDTO> getUserDistribution() {
        return profileClient.getUserDistribution();
    }

    public Mono<List<AuditLogDTO>> getRecentActivities() {
        log.info("calling audit recent activites");
        return auditClient.getRecentActivities();
    }
}

