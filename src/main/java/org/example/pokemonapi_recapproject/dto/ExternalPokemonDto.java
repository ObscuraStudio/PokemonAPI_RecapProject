package org.example.pokemonapi_recapproject.dto;

import java.util.List;

public record ExternalPokemonDto(
        int id,
        String name,
        int height,
        int weight,
        List<TypeSlot> types,
        Sprites sprites) {
}