package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<StatsResponseDTO> getTotalUsers() {
        return webClientBuilder.build()
                .get()
                .uri("http://AUTHUSERSERVICE/api/v1/auth/users/total-count")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }
}
