package com.jobsetu.authuserservice.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@Slf4j
@RequestMapping("/api/v1/auth/oauth2")
public class OAuth2Controller {

    @GetMapping("/authorize/google")
    public void googleLogin(@RequestParam String role, HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.getSession().setAttribute("role", role);
        String authUserServiceUrl = "http://localhost:8085/oauth2/authorization/google?prompt=select_account";
        response.sendRedirect(authUserServiceUrl);
    }

    @GetMapping("/authorize/facebook")
    public void facebookLogin(@RequestParam String role, HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.getSession().setAttribute("role", role);
        response.sendRedirect(
                "http://localhost:8085/oauth2/authorization/facebook?prompt=select_account"
        );
    }
}
