package org.example.pokemonapi_recapproject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NicknameUpdateRequest(
        @NotBlank
        @Size(min = 1, max = 30)
        String nickname
) {
}