package org.example.pokemonapi_recapproject.dto;

public record ComparisonResponse(
        String heavierPokemon,
        int weightDifference,
        String tallerPokemon,
        int heightDifference
) {
}
