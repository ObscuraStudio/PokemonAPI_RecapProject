package org.example.pokemonapi_recapproject.service;

import org.example.pokemonapi_recapproject.dto.ExternalPokemonDto;
import org.example.pokemonapi_recapproject.dto.PokemonResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class PokeService {

    private final RestClient pokeApiClient;

    public PokeService(RestClient pokeApiClient) {   // bean from Spring
        this.pokeApiClient = pokeApiClient;
    }

    public PokemonResponse getPokemon(String name) {
        ExternalPokemonDto raw = pokeApiClient.get()
                .uri("/pokemon/{name}", name.toLowerCase())
                .retrieve()
                .body(ExternalPokemonDto.class);

        return new PokemonResponse(
                raw.id(),
                raw.name(),
                raw.sprites().other().officialArtwork().frontDefault(),
                raw.height(),
                raw.weight(),
                raw.types().stream().map(t -> t.type().name()).toList());
    }
}
