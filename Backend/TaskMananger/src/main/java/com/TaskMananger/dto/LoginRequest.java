package com.TaskMananger.dto;

public record LoginRequest(
        String emailOrUsername,
        String password) {

}
