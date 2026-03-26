package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobApplicationClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<List<LocalDateTime>> getWeeklyApplications() {
        return webClientBuilder.build()
                .get()
                .uri("http://JOBAPPLICATION-SERVICE/api/v1/applications/stats/weekly")
                .retrieve()
                .bodyToFlux(LocalDateTime.class)
                .collectList();
    }

    public Mono<StatsResponseDTO> getTotalApplications() {
        return webClientBuilder.build()
                .get()
                .uri("http://JOBAPPLICATION-SERVICE/api/v1/applications/stats/total")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }
}