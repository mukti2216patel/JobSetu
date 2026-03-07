package com.jobsetu.authuserservice.config;

import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
@Component
public class CustomAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {
    private final DefaultOAuth2AuthorizationRequestResolver defaultResolver;

    public CustomAuthorizationRequestResolver(ClientRegistrationRepository repo) {
        this.defaultResolver = new DefaultOAuth2AuthorizationRequestResolver(repo, "/oauth2/authorization");
    }

    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
        String role = request.getParameter("role");
        return customize(defaultResolver.resolve(request), role);
    }

    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
        String role = request.getParameter("role");
        return customize(defaultResolver.resolve(request, clientRegistrationId), role);
    }

    private OAuth2AuthorizationRequest customize(OAuth2AuthorizationRequest req, String role) {
        if (req == null) return null;
        String newState = (role != null) ? req.getState() + "__ROLE__" + role : req.getState();
        return OAuth2AuthorizationRequest.from(req)
                .state(newState)
                .additionalParameters(params -> params.put("prompt", "select_account"))
                .build();
    }
}
