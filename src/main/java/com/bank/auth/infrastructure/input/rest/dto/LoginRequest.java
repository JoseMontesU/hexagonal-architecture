package com.bank.auth.infrastructure.input.rest.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
