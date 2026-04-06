package com.itbook.dto;

public record CodeLanguageDto(
        String id,
        String displayName,
        boolean available,
        String statusMessage,
        String starterCode
) {
}
