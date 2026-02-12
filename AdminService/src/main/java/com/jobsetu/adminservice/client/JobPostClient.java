package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
@Service
@RequiredArgsConstructor
public class JobPostClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<StatsResponseDTO> getActiveJobs() {
        return webClientBuilder.build()
                .get()
                .uri("http://JOBPOSTSERVICE/api/v1/jobs/active/count")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }
}
