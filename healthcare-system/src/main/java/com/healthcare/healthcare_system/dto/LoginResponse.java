package com.healthcare.healthcare_system.dto;

import com.healthcare.healthcare_system.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private String token;

    private String tokenType;

    private String username;

    private Role role;

    private Long staffId;

    private String fullName;
}