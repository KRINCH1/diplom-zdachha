package com.itbook.dto;

public record CodeExecutionResponse(
        String language,
        String displayName,
        boolean available,
        String status,
        String message,
        String stdout,
        String stderr,
        long executionTimeMs
) {
}
