package com.example.MiniBank.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long accountId;
    private long accountNumber;
    private String username;
}