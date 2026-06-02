package org.example.pokemonapi_recapproject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FavoriteRequest(
        @NotBlank
        @Size(min = 2, max = 15)
        String pokemonName,
        @NotBlank
        @Size(min = 2, max = 15)
        String nickname
) {
}
