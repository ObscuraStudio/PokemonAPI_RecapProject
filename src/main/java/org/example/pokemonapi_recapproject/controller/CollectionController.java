package org.example.pokemonapi_recapproject.controller;

import jakarta.validation.Valid;
import org.example.pokemonapi_recapproject.dto.FavoriteRequest;
import org.example.pokemonapi_recapproject.model.Favorite;
import org.example.pokemonapi_recapproject.service.PokeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping
    public List<Favorite> getAllFavorites() {
        return pokeService.getAllFavorites();
    }

    @GetMapping("/{id}")
    public Favorite getFavorite(@PathVariable String id) {
        return pokeService.getFavoriteById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteFavorite(@PathVariable String id) {
        pokeService.deleteFavoriteById(id);
    }
}
