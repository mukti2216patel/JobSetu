package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.JobDTO;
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
public class JobPostClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<StatsResponseDTO> getActiveJobs() {
        return webClientBuilder.build()
                .get()
                .uri("http://JOBPOST-SERVICE/api/v1/jobs/active/count")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }

    public Mono<List<LocalDateTime>> getWeeklyJobs() {
        return webClientBuilder.build()
                .get()
                .uri("http://JOBPOST-SERVICE/api/v1/jobs/stats/weekly")
                .retrieve()
                .bodyToFlux(LocalDateTime.class)
                .collectList();
    }

    public Mono<List<JobDTO>> getTopJobs() {
        return webClientBuilder.build()
                .get()
                .uri("http://JOBPOST-SERVICE/api/v1/jobs/stats/top")
                .retrieve()
                .bodyToFlux(JobDTO.class)
                .collectList();
    }

}
