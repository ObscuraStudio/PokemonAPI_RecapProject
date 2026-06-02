package org.example.pokemonapi_recapproject.service;

import org.example.pokemonapi_recapproject.dto.ExternalPokemonDto;
import org.example.pokemonapi_recapproject.dto.FavoriteRequest;
import org.example.pokemonapi_recapproject.dto.PokemonResponse;
import org.example.pokemonapi_recapproject.model.Favorite;
import org.example.pokemonapi_recapproject.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Service
public class PokeService {

    private final RestClient pokeApiClient;
    private final FavoriteRepository favoriteRepository;

    public PokeService(RestClient pokeApiClient, FavoriteRepository favoriteRepository) {   // bean from Spring
        this.pokeApiClient = pokeApiClient;
        this.favoriteRepository = favoriteRepository;
    }


    //get the Pokemon from the API completely raw

    public PokemonResponse getPokemon(String name) {
        ExternalPokemonDto raw = pokeApiClient.get()
                .uri("/pokemon/{name}", name.toLowerCase())
                .retrieve()
                .body(ExternalPokemonDto.class);

        // transforms the raw data into a response (DTO)
        return new PokemonResponse(
                raw.id(),
                raw.name(),
                raw.sprites().other().officialArtwork().frontDefault(),
                raw.height(),
                raw.weight(),
                raw.types().stream().map(t -> t.type().name()).toList());
    }

    // create a new favorite from a request, also raw data

    public Favorite createFavorite(FavoriteRequest request) {
        ExternalPokemonDto raw = pokeApiClient.get()           // step 1: check it exists + fetch
                .uri("/pokemon/{name}", request.pokemonName().toLowerCase())
                .retrieve()
                .body(ExternalPokemonDto.class);

        // transform the raw data into a favorite with additional UUID and a nickname, the client gives with the request
        Favorite favorite = new Favorite(
                UUID.randomUUID().toString(),                  // step 3: generate id
                String.valueOf(raw.id()),                      // int → String (see note)
                request.nickname(),
                raw.name(),
                raw.sprites().other().officialArtwork().frontDefault(),
                raw.height(),
                raw.weight(),
                raw.types().stream().map(t -> t.type().name()).toList()
        );

        return favoriteRepository.save(favorite);
    }
}
