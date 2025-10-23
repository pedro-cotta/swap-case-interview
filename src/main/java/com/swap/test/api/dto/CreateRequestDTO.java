package com.swap.test.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRequestDTO(@NotBlank String user, @NotBlank String repository, @NotBlank String webhookUrl,
                               String githubToken) {
}
