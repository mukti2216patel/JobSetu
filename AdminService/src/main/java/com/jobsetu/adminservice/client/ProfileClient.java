package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
@Service
@RequiredArgsConstructor
public class ProfileClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<StatsResponseDTO> getPendingCompanies() {
        return webClientBuilder.build()
                .get()
                .uri("http://PROFILESERVICE/api/v1/profile/company/pending/count")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }
}
