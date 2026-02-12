package com.jobsetu.adminservice.controllers;

import com.jobsetu.adminservice.dto.DashboardStatsDTO;
import com.jobsetu.adminservice.services.DashboardStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {
    private final DashboardStatsService statsService;
    // Normal API
    @GetMapping("/stats")
    public Mono<DashboardStatsDTO> getStats() {
        return statsService.getStats();
    }

    @GetMapping(value = "/stats/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<DashboardStatsDTO> streamStats() {
        return Flux.interval(Duration.ofSeconds(10))
                .flatMap(seq -> statsService.getStats());
    }
}
