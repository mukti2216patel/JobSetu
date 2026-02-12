package com.jobsetu.apigateway.filters;
import com.jobsetu.apigateway.security.JwtAuthenticationToken;
import com.jobsetu.apigateway.security.JwtReactiveAuthenticationManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import java.util.Map;

@Slf4j
@Order(-100)
public class JwtAuthFilter implements WebFilter {

    private final JwtReactiveAuthenticationManager authenticationManager;

    public JwtAuthFilter(JwtReactiveAuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String token = (authHeader != null && authHeader.startsWith("Bearer "))
                ? authHeader.substring(7)
                : exchange.getRequest().getQueryParams().getFirst("token");

        if (token == null) {
            return chain.filter(exchange);
        }

        JwtAuthenticationToken authToken = new JwtAuthenticationToken(token);

        return authenticationManager.authenticate(authToken)
                .flatMap(auth -> {
                    Map<String, Object> claims = (Map<String, Object>) auth.getPrincipal();
                    String userId = claims.get("id").toString();
                    String email = claims.get("sub").toString();
                    log.info("Authenticated userId: {}", userId);
                    log.info("Authorities: {}", auth.getAuthorities());

                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(r -> r.headers(h -> {
                                h.remove("X-USER-ID");
                                h.remove("X-USER-EMAIL");
                                h.add("X-USER-EMAIL" , email);
                                h.add("X-USER-ID", userId);
                            }))
                            .build();

                    return chain.filter(mutatedExchange)
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
                })
                .onErrorResume(e -> {
                    log.warn("Authentication error: {}", e.getMessage());
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Authentication failed, returning 401");
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }));
    }
}