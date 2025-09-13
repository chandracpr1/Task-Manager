package com.TaskMananger.dto;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long accessExpiresIn,
        String refreshToken,
        UserDto user) {

}
