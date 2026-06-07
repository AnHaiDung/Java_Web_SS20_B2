package com.demo.ss20_b2.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token khong duoc de trong")
        String refreshToken
) {
}
