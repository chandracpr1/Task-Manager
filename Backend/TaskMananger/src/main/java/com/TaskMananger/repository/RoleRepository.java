package com.TaskMananger.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.TaskMananger.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
