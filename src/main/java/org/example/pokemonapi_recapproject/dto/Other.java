package org.example.pokemonapi_recapproject.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Other(
        @JsonProperty("official-artwork")
        OfficialArtwork officialArtwork
) {
}