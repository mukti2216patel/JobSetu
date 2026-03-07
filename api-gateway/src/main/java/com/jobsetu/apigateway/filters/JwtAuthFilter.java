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

        String token = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        } else {
            token = exchange.getRequest().getQueryParams().getFirst("token");
        }

        if (token == null) {
            return chain.filter(exchange);
        }

        log.info("Incoming token: {}", token);

        JwtAuthenticationToken authToken = new JwtAuthenticationToken(token);

        return authenticationManager.authenticate(authToken)
                .flatMap(auth -> {

                    Map<String, Object> claims = (Map<String, Object>) auth.getPrincipal();
                    log.info("Principal Value: {}", auth.getPrincipal());
                    String userId = claims.get("id").toString();
                    if (userId == null ) {
                        return Mono.empty();
                    }
                    Object subObj = claims.get("sub");
                    if (subObj == null) subObj = claims.get("email");
                    String email = (subObj != null) ? subObj.toString() : "UNKNOWN";

                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(r -> r.headers(h -> {
                                h.set("X-USER-ID", userId);
                                h.set("X-USER-EMAIL", email);
                            }))
                            .build();

                    return chain.filter(mutatedExchange)
                            .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
                })
                .onErrorResume(e -> {
                    log.error("JWT Error: {}", e.getMessage());  // 🔥 IMPORTANT
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                });
    }
}