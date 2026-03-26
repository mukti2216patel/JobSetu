package com.jobsetu.authuserservice.DTO;

import com.jobsetu.authuserservice.entities.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecentUserDTO {
    private Long id;
    private String name;
    private String email;
    private String role;
    private String status;
    private OffsetDateTime lastActive;
}