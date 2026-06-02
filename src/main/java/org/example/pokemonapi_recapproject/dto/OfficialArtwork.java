package org.example.pokemonapi_recapproject.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OfficialArtwork(
        @JsonProperty("front_default")
        String frontDefault) {
}