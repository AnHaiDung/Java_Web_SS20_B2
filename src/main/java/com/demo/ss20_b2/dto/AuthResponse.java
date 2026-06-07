package com.demo.ss20_b2.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType
) {
}
