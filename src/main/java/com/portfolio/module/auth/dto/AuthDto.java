package com.portfolio.module.auth.dto;

import com.portfolio.module.auth.domain.AdminRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.UUID;

public final class AuthDto {

    private AuthDto() {}

    public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ) {}

    public record LogoutRequest(String refreshToken) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    @Builder
    public record UserResponse(
        UUID id,
        String email,
        String name,
        String avatar,
        AdminRole role
    ) {}

    @Builder
    public record LoginResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        UserResponse user
    ) {}

    @Builder
    public record RefreshResponse(
        String accessToken,
        long expiresIn
    ) {}
}
