package org.example.pokemonapi_recapproject.dto;


public record TypeSlot(
        int slot,
        TypeInfo type        // matches "type": { "name": ... }
) {
}
