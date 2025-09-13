package com.TaskMananger.service;

import java.util.Optional;

import org.apache.coyote.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.TaskMananger.entity.User;
import com.TaskMananger.repository.RoleRepository;
import com.TaskMananger.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepository, RoleRepository roles, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional
    public User register(String username, String email, String rawPassword, String fullName)
            throws BadRequestException {
        String u = username.trim().toLowerCase();
        String e = email.trim().toLowerCase();
        if (userRepository.existsByUsername(u))
            throw new BadRequestException("Username already in use");

        if (userRepository.existsByEmail(e))
            throw new BadRequestException("Email already in use");

        User user = new User();
        user.setUsername(u);
        user.setEmail(e);
        user.setFullName(fullName);
        user.setStatus("ACTIVE");
        user.setPasswordHash(encoder.encode(rawPassword));
        user.getRoles().add(roles.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Missing Role_USER")));
        return userRepository.save(user);
    }

    public Optional<User> findByEmailOrUsername(String emailOrUsername) {
        String s = emailOrUsername.trim().toLowerCase();
        return userRepository.findByEmail(s).or(() -> userRepository.findByUsername(s));
    }
}
