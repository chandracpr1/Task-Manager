package com.TaskMananger.dto;

import java.util.Set;

public record UserDto(
        String id,
        String username,
        String email,
        String fullName,
        boolean emailVerified,
        String status,
        Set<String> roles) {

}
