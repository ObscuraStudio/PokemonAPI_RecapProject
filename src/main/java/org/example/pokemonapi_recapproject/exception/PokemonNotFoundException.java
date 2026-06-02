package org.example.pokemonapi_recapproject.exception;

public class PokemonNotFoundException extends RuntimeException {
    public PokemonNotFoundException(String name) {
        super("Pokemon not found: " + name);
    }
}
