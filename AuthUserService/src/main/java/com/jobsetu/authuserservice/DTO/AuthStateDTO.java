package com.jobsetu.authuserservice.DTO;
public record AuthStateDTO(
        boolean authenticated,
        boolean emailVerified
) {}
