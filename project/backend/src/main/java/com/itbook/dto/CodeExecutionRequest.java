package com.itbook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodeExecutionRequest(
        @NotBlank(message = "Language is required")
        String language,
        @NotBlank(message = "Code is required")
        @Size(max = 12000, message = "Code is too large")
        String code
) {
}
