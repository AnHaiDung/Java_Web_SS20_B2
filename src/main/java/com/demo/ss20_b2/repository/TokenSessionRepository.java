package com.demo.ss20_b2.repository;

import com.demo.ss20_b2.entity.TokenSession;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {

    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);

    List<TokenSession> findByAccountUsername(String username);
}
