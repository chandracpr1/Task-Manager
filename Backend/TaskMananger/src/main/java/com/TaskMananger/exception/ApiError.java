package com.TaskMananger.exception;

import java.time.Instant;

public record ApiError(int status, String message, Instant timestamp) {
    public static ApiError of(int status, String msg) {
        return new ApiError(status, msg, Instant.now());
    }
}
