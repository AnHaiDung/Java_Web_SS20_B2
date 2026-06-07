package com.demo.ss20_b2.service;

import com.demo.ss20_b2.dto.AuthResponse;
import com.demo.ss20_b2.dto.LoginRequest;
import com.demo.ss20_b2.dto.RefreshTokenRequest;
import com.demo.ss20_b2.entity.Account;
import com.demo.ss20_b2.entity.TokenSession;
import com.demo.ss20_b2.repository.AccountRepository;
import com.demo.ss20_b2.repository.TokenSessionRepository;
import com.demo.ss20_b2.security.JwtService;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtService jwtService;

    @Value("${jwt-refresh-expired}")
    private Long refreshTokenExpired;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        Account account = accountRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Tai khoan khong ton tai"));

        TokenSession tokenSession = new TokenSession();
        tokenSession.setAccount(account);
        tokenSession.setRefreshTokenValue(UUID.randomUUID().toString());
        tokenSession.setRevoked(false);
        tokenSession.setExpired(false);
        tokenSession.setExpiredAt(LocalDateTime.now().plusNanos(refreshTokenExpired * 1_000_000));
        TokenSession savedSession = tokenSessionRepository.save(tokenSession);

        String accessToken = jwtService.generateAccessToken(account, savedSession.getId());
        return new AuthResponse(accessToken, savedSession.getRefreshTokenValue(), "Bearer");
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        TokenSession tokenSession = tokenSessionRepository.findByRefreshTokenValue(request.refreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token khong hop le"));

        if (!isRefreshSessionUsable(tokenSession)) {
            tokenSession.setExpired(true);
            tokenSessionRepository.save(tokenSession);
            throw new IllegalArgumentException("Refresh token da het han hoac da bi thu hoi");
        }

        String accessToken = jwtService.generateAccessToken(tokenSession.getAccount(), tokenSession.getId());
        return new AuthResponse(accessToken, tokenSession.getRefreshTokenValue(), "Bearer");
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        TokenSession currentSession = tokenSessionRepository.findByRefreshTokenValue(request.refreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token khong hop le"));

        tokenSessionRepository.findByAccountUsername(currentSession.getAccount().getUsername())
                .stream()
                .filter(session -> session.getRefreshTokenValue().equals(request.refreshToken()))
                .forEach(session -> {
                    session.setRevoked(true);
                    tokenSessionRepository.save(session);
                });

        SecurityContextHolder.clearContext();
    }

    private boolean isRefreshSessionUsable(TokenSession tokenSession) {
        return !Boolean.TRUE.equals(tokenSession.getRevoked())
                && !Boolean.TRUE.equals(tokenSession.getExpired())
                && tokenSession.getExpiredAt().isAfter(LocalDateTime.now());
    }
}
