package com.jobsetu.apigateway.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Map;

public class JwtAuthenticationToken extends AbstractAuthenticationToken {

    private final String token;
    private final Map<String , Object> claims;


    public JwtAuthenticationToken(String token) {
        super(null);
        this.token = token;
        this.claims = null;
        setAuthenticated(false);
    }

    public JwtAuthenticationToken(Map<String , Object> claims,
                                  Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.token = null;
        this.claims = claims;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    @Override
    public Object getPrincipal() {
        return claims;
    }
}
