package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.CompanyStatsDTO;
import com.jobsetu.adminservice.dto.ProfileStatsDTO;
import com.jobsetu.adminservice.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<StatsResponseDTO> getPendingCompanies() {
        return webClientBuilder.build()
                .get()
                .uri("http://PROFILE-SERVICE/api/v1/profile/company/pending/count")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }

    public Mono<ProfileStatsDTO> getUserDistribution() {
        return webClientBuilder.build()
                .get()
                .uri("http://PROFILE-SERVICE/api/v1/profile/stats")
                .retrieve()
                .bodyToMono(ProfileStatsDTO.class);
    }

    public Mono<List<CompanyStatsDTO>> getTopCompanies() {
        return webClientBuilder.build()
                .get()
                .uri("http://PROFILE-SERVICE/api/v1/profile/stats/company/top")
                .retrieve()
                .bodyToFlux(CompanyStatsDTO.class)
                .collectList();
    }
}
