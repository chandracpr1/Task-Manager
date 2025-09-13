package com.TaskMananger.service;

import java.time.Instant;

import org.apache.coyote.BadRequestException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.TaskMananger.dto.AuthResponse;
import com.TaskMananger.dto.LoginRequest;
import com.TaskMananger.dto.RegisterRequest;
import com.TaskMananger.dto.UserDto;
import com.TaskMananger.entity.Role;
import com.TaskMananger.entity.User;
import com.TaskMananger.exception.UnauthorizedException;
import com.TaskMananger.repository.RefreshTokenRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final UserService userService;
    private final JwtService jwtService;
    private RefreshTokenRepository refreshTokenRepository;

    public AuthService(AuthenticationManager am, UserService us, JwtService js,
            RefreshTokenRepository refreshTokenRepository) {
        this.authManager = am;
        this.userService = us;
        this.jwtService = js;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req, String userAgent, String ip) throws BadRequestException {
        var user = userService.register(req.username(), req.email(), req.password(), req.fullName());
        return issueTokens(user, userAgent, ip);
    }

    @Transactional
    public AuthResponse login(LoginRequest req, String userAgent, String ip) {
        var user = userService.findByEmailOrUsername(req.emailOrUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        // let AuthenticationManager verify password (or manual check)
        authManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), req.password()));
        user.setLastLoginAt(Instant.now());
        return issueTokens(user, userAgent, ip);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken, String userAgent, String ip) {
        var verified = jwtService.verifyRefresh(rawRefreshToken);
        // Rotate refresh tokens for better security
        jwtService.revoke(verified.db());
        var user = verified.user();
        return issueTokens(user, userAgent, ip);
    }

    @Transactional
    public void logoutAll(User user) {
        // simple: delete all refresh tokens for this user
        // or mark them revoked; example below deletes
        refreshTokenRepository.deleteByUser(user);
    }

    private AuthResponse issueTokens(User user, String userAgent, String ip) {
        String access = jwtService.newAccessToken(user);
        String refresh = jwtService.newRefreshToken(user, userAgent, ip);
        var dto = new UserDto(
                user.getId().toString(), user.getUsername(), user.getEmail(),
                user.getFullName(), user.isEmailVerified(), user.getStatus(),
                user.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet()));
        long ttl = java.time.Duration.ofMinutes(15).toSeconds(); // keep in sync with config
        return new AuthResponse("Bearer", access, ttl, refresh, dto);
    }
}
