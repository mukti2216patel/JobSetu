package com.jobsetu.adminservice.controllers;

import com.jobsetu.adminservice.dto.*;
import com.jobsetu.adminservice.services.DashboardStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@Slf4j
public class AdminDashboardController {
    private final DashboardStatsService statsService;

    @GetMapping("/stats")
    public Mono<DashboardStatsDTO> getStats() {
        return statsService.getStats();
    }

    @GetMapping(value = "/stats/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<DashboardStatsDTO> streamStats() {
        return Flux.interval(Duration.ofSeconds(10))
                .flatMap(seq -> statsService.getStats());
    }

    @GetMapping(value = "/jobs/top/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<List<JobDTO>> streamTopJobs() {
        return Flux.interval(Duration.ofSeconds(5))
                .flatMap(seq -> statsService.getTopJobs());
    }

    @GetMapping(value = "/companies/top/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<List<CompanyStatsDTO>> streamTopCompanies() {
        return Flux.interval(Duration.ofSeconds(5))
                .flatMap(seq -> statsService.getTopCompanies());
    }

    @GetMapping(value = "/user-distribution/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ProfileStatsDTO> streamUserDistribution() {
        return Flux.interval(Duration.ofSeconds(15))
                .flatMap(seq -> statsService.getUserDistribution());
    }

    @GetMapping("/activity")
    public Mono<List<ActivityDTO>> getActivity() {
        return statsService.getWeeklyActivity();
    }

    @GetMapping(value = "/users/recent", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<List<UserDTO>> getRecentUsers() {
        return Flux.interval(Duration.ofSeconds(5))
                .flatMap(seq -> statsService.getRecentUsers());
    }

    @DeleteMapping("/users/{id}")
    public Mono<Void> deleteUser(@PathVariable Long id) {
        return statsService.deleteUser(id);
    }

    @GetMapping(value = "/recent-activities", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AuditLogDTO> getRecentActivities() {
        return Flux.interval(Duration.ofSeconds(10))
                .flatMap(seq -> statsService.getRecentActivities())
                .flatMapIterable(list -> list)
                .doOnError(err -> log.error("SSE error", err));
    }
}
