package com.TaskMananger.repository;

import java.lang.foreign.Linker.Option;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.TaskMananger.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

}
