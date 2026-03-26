package com.jobsetu.adminservice.client;

import com.jobsetu.adminservice.dto.AuditLogDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditClient {

    private final WebClient.Builder webClientBuilder;

    public Mono<List<AuditLogDTO>> getRecentActivities() {
        return webClientBuilder.build()
                .get()
                .uri("http://AUDIT-SERVICE/api/v1/audit/recent")
                .retrieve()
                .bodyToFlux(AuditLogDTO.class)
                .collectList();
    }
}
