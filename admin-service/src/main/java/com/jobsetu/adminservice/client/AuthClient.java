package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.StatsResponseDTO;
import com.jobsetu.adminservice.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<StatsResponseDTO> getTotalUsers() {
        return webClientBuilder.build()
                .get()
                .uri("http://AUTHUSER-SERVICE/api/v1/auth/users/total-count")
                .retrieve()
                .bodyToMono(StatsResponseDTO.class);
    }

    public Mono<List<UserDTO>> getRecentUsers() {
        return webClientBuilder.build()
                .get()
                .uri("http://AUTHUSER-SERVICE/api/v1/auth/users/recent")
                .retrieve()
                .bodyToFlux(UserDTO.class)
                .collectList();
    }

    public Mono<Void> deleteUser(Long userId) {
        return webClientBuilder.build()
                .delete()
                .uri("http://AUTHUSER-SERVICE/api/v1/auth/users/" + userId)
                .retrieve()
                .bodyToMono(Void.class);
    }
}
