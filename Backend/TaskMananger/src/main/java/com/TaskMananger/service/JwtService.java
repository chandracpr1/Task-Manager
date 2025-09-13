package com.TaskMananger.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.TaskMananger.entity.RefreshToken;
import com.TaskMananger.entity.User;
import com.TaskMananger.exception.UnauthorizedException;
import com.TaskMananger.repository.RefreshTokenRepository;
import com.TaskMananger.security.JwtTokenProvider;

import lombok.var;

@Service
public class JwtService {

    private final JwtTokenProvider jwtTokenProvider;

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${security.jwt.refresh-ttl-days}")
    private long refreshTtlDays;

    public JwtService(JwtTokenProvider jwtTokenProvider, RefreshTokenRepository refreshTokenRepository) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String newAccessToken(User user) {
        return jwtTokenProvider.generateAccessToken(user);
    }

    public String newRefreshToken(User user, String userAgent, String ip) {
        String raw = UUID.randomUUID() + "." + UUID.randomUUID();
        String hash = sha256(raw);
        var rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(hash);
        rt.setIssuedAt(Instant.now());
        rt.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshTtlDays)));
        rt.setUserAgent(userAgent);
        rt.setIpAddress(ip);
        refreshTokenRepository.save(rt);
        return raw;
    }

    public record VerifiedRefresh(User user, RefreshToken db) {

    }

    public VerifiedRefresh verifyRefresh(String raw) {
        var db = refreshTokenRepository.findByTokenHashAndRevokedFalse(sha256(raw))
                .orElseThrow(() -> new UnauthorizedException("Refresh Token Expired"));
        return new VerifiedRefresh(db.getUser(), db);
    }

    public void revoke(RefreshToken token) {
        token.setRevoked(true);
        token.setRevokedAt(Instant.now());
        refreshTokenRepository.save(token);
    }

    private static String sha256(String s) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            return java.util.HexFormat.of().formatHex(md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
