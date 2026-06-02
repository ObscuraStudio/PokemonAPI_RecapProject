package org.example.pokemonapi_recapproject.controller;

import jakarta.validation.Valid;
import org.example.pokemonapi_recapproject.dto.FavoriteRequest;
import org.example.pokemonapi_recapproject.model.Favorite;
import org.example.pokemonapi_recapproject.service.PokeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collection")
public class CollectionController {

    private final PokeService pokeService;

    public CollectionController(PokeService pokeService) {
        this.pokeService = pokeService;
    }

    @PostMapping
    public Favorite addFavorite(@RequestBody @Valid FavoriteRequest request) {
        return pokeService.createFavorite(request);
    }
}
