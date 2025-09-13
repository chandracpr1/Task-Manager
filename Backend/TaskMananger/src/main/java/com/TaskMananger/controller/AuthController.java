package com.TaskMananger.controller;

import java.util.UUID;

import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.TaskMananger.dto.AuthResponse;
import com.TaskMananger.dto.LoginRequest;
import com.TaskMananger.dto.RefreshTokenRequest;
import com.TaskMananger.dto.RegisterRequest;
import com.TaskMananger.dto.UserDto;
import com.TaskMananger.entity.Role;
import com.TaskMananger.repository.UserRepository;
import com.TaskMananger.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {
    private final AuthService authService;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(AuthService authService, UserRepository users, PasswordEncoder encoder) {
        this.authService = authService;
        this.users = users;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req,
            HttpServletRequest http) throws BadRequestException {
        var ua = http.getHeader("User-Agent");
        var ip = http.getRemoteAddr();
        var resp = authService.register(req, ua, ip);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req, HttpServletRequest http) {
        var ua = http.getHeader("User-Agent");
        var ip = http.getRemoteAddr();
        var resp = authService.login(req, ua, ip);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest req,
            HttpServletRequest http) {
        var ua = http.getHeader("User-Agent");
        var ip = http.getRemoteAddr();
        return ResponseEntity.ok(authService.refresh(req.refreshToken(), ua, ip));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me(Authentication auth) {
        if (auth == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        UUID userId = UUID.fromString(auth.getName()); // set in filter
        var user = users.findById(userId).orElseThrow();
        var dto = new UserDto(
                user.getId().toString(), user.getUsername(), user.getEmail(),
                user.getFullName(), user.isEmailVerified(), user.getStatus(),
                user.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet()));
        return ResponseEntity.ok(dto);
    }
}
