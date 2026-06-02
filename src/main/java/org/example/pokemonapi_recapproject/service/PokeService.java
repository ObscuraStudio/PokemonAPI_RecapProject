package org.example.pokemonapi_recapproject.service;

import org.example.pokemonapi_recapproject.dto.*;
import org.example.pokemonapi_recapproject.exception.CollectionEntryNotFoundException;
import org.example.pokemonapi_recapproject.exception.PokemonNotFoundException;
import org.example.pokemonapi_recapproject.model.Favorite;
import org.example.pokemonapi_recapproject.repository.FavoriteRepository;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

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
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new PokemonNotFoundException(name);
                })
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
        ExternalPokemonDto raw = pokeApiClient.get()
                .uri("/pokemon/{name}", request.pokemonName().toLowerCase())
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new PokemonNotFoundException(request.pokemonName());
                })
                .body(ExternalPokemonDto.class);

        // transform the raw data into a favorite with additional UUID and a nickname, the client gives with the request
        Favorite favorite = new Favorite(
                UUID.randomUUID().toString(),
                String.valueOf(raw.id()),
                request.nickname(),
                raw.name(),
                raw.sprites().other().officialArtwork().frontDefault(),
                raw.height(),
                raw.weight(),
                raw.types().stream().map(t -> t.type().name()).toList()
        );

        return favoriteRepository.save(favorite);
    }

    public Favorite updateNickname(String id, NicknameUpdateRequest request) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new CollectionEntryNotFoundException(id));

        favorite.setNickname(request.nickname());   // only touch the nickname
        return favoriteRepository.save(favorite);
    }

    public Favorite getFavoriteById(String id) {
        return favoriteRepository.findById(id)
                .orElseThrow(() -> new CollectionEntryNotFoundException(id));
    }

    public List<Favorite> getAllFavorites() {
        return favoriteRepository.findAll();
    }

    public void deleteFavoriteById(String id) {
        if (!favoriteRepository.existsById(id)) {
            throw new CollectionEntryNotFoundException(id);
        }
        favoriteRepository.deleteById(id);
    }

    public PokemonResponse getRandomPokemon() {
        int randomId = ThreadLocalRandom.current().nextInt(1, 152);
        return getPokemon(String.valueOf(randomId));
    }

    public List<Favorite> searchFavorites(String name) {
        return favoriteRepository
                .findByPokemonNameContainingIgnoreCaseOrNicknameContainingIgnoreCase(name, name);
    }

    public List<TypePokemonResponse> getPokemonByType(String type) {
        TypeApiResponse response = pokeApiClient.get()
                .uri("/type/{type}", type.toLowerCase())
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new PokemonNotFoundException(type);   // reuse your existing exception
                })
                .body(TypeApiResponse.class);

        return response.pokemon().stream()
                .map(slot -> new TypePokemonResponse(
                        extractId(slot.pokemon().url()),
                        slot.pokemon().name()))
                .toList();
    }

    private int extractId(String url) {
        String[] parts = url.split("/");          // ".../pokemon/4/" -> [..., "pokemon", "4"]
        return Integer.parseInt(parts[parts.length - 1]);
    }

    public ComparisonResponse comparePokemon(String name1, String name2) {
        PokemonResponse p1 = getPokemon(name1);   // call 1 (+ 404 handling, mapping)
        PokemonResponse p2 = getPokemon(name2);   // call 2

        String heavier = p1.weight() >= p2.weight() ? p1.pokemonName() : p2.pokemonName();
        int weightDiff = Math.abs(p1.weight() - p2.weight());

        String taller = p1.height() >= p2.height() ? p1.pokemonName() : p2.pokemonName();
        int heightDiff = Math.abs(p1.height() - p2.height());

        return new ComparisonResponse(heavier, weightDiff, taller, heightDiff);
    }
}
