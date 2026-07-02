package com.portfolio.module.auth;

import com.portfolio.config.JwtProperties;
import com.portfolio.infrastructure.security.AdminUserPrincipal;
import com.portfolio.infrastructure.security.JwtService;
import com.portfolio.infrastructure.security.LoginRateLimiter;
import com.portfolio.module.auth.domain.AdminUser;
import com.portfolio.module.auth.domain.AdminUserRepository;
import com.portfolio.module.auth.domain.RefreshToken;
import com.portfolio.module.auth.domain.RefreshTokenRepository;
import com.portfolio.module.auth.dto.AuthDto;
import com.portfolio.module.auth.dto.AuthMapper;
import com.portfolio.shared.base.AuditorContext;
import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.response.ApiError;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AdminUserRepository adminUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuthMapper authMapper;
    private final LoginRateLimiter loginRateLimiter;

    @Transactional
    public AuthDto.LoginResponse login(AuthDto.LoginRequest request, String clientKey) {
        loginRateLimiter.check(clientKey);

        AdminUser user = adminUserRepository.findByEmailIgnoreCase(request.email().trim())
            .orElseThrow(() -> new BusinessException(
                ApiError.AUTH_UNAUTHORIZED,
                "Invalid email or password"));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(ApiError.FORBIDDEN, "Account is disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(
                ApiError.AUTH_UNAUTHORIZED,
                "Invalid email or password");
        }

        try {
            AuditorContext.setAuditor(user.getEmail());
            user.setLastLoginAt(Instant.now());
            adminUserRepository.save(user);

            String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
            String refreshToken = createRefreshToken(user);

            return AuthDto.LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .user(authMapper.toUserResponse(user))
                .build();
        } finally {
            AuditorContext.clear();
        }
    }

    @Transactional
    public void logout(AuthDto.LogoutRequest request) {
        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            revokeRefreshToken(request.refreshToken());
        }
        SecurityContextHolder.clearContext();
    }

    @Transactional
    public AuthDto.RefreshResponse refresh(AuthDto.RefreshRequest request) {
        RefreshToken storedToken = refreshTokenRepository
            .findByTokenHashAndDeletedFalse(hashToken(request.refreshToken()))
            .orElseThrow(() -> new BusinessException(ApiError.TOKEN_INVALID, "Refresh token invalid"));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new BusinessException(ApiError.TOKEN_INVALID, "Refresh token expired");
        }

        AdminUser user = storedToken.getUser();
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException(ApiError.FORBIDDEN, "Account is disabled");
        }

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());

        return AuthDto.RefreshResponse.builder()
            .accessToken(accessToken)
            .expiresIn(jwtService.getAccessTokenExpirationSeconds())
            .build();
    }

    public AuthDto.UserResponse me() {
        AdminUserPrincipal principal = currentPrincipal();
        AdminUser user = adminUserRepository.findByIdAndDeletedFalse(principal.getId())
            .orElseThrow(() -> new BusinessException(ApiError.AUTH_UNAUTHORIZED, "User not found"));
        return authMapper.toUserResponse(user);
    }

    public AdminUserPrincipal currentPrincipal() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof AdminUserPrincipal adminUserPrincipal) {
            return adminUserPrincipal;
        }
        throw new BusinessException(ApiError.AUTH_UNAUTHORIZED, "Unauthorized");
    }

    private String createRefreshToken(AdminUser user) {
        String rawToken = generateRawToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(Instant.now().plusSeconds(jwtProperties.getRefreshTokenExpirationDays() * 86400L));

        try {
            AuditorContext.setAuditor(user.getEmail());
            refreshTokenRepository.save(refreshToken);
        } finally {
            AuditorContext.clear();
        }

        return rawToken;
    }

    private void revokeRefreshToken(String rawToken) {
        refreshTokenRepository.findByTokenHashAndDeletedFalse(hashToken(rawToken))
            .ifPresent(token -> {
                token.revoke();
                refreshTokenRepository.save(token);
            });
    }

    private static String generateRawToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
