package org.example.pokemonapi_recapproject.dto;

import java.util.List;

public record PokemonResponse(
        int pokemonId,
        String pokemonName,
        String pictureUrl,
        int height,
        int weight,
        List<String> types
) {
}
