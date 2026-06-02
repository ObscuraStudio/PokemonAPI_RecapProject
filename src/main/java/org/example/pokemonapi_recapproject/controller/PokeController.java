package org.example.pokemonapi_recapproject.controller;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.example.pokemonapi_recapproject.dto.ComparisonResponse;
import org.example.pokemonapi_recapproject.dto.PokemonResponse;
import org.example.pokemonapi_recapproject.dto.TypePokemonResponse;
import org.example.pokemonapi_recapproject.service.PokeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/pokemon")
@Validated
public class PokeController {

    private final PokeService pokeService;

    public PokeController(PokeService pokeService) {
        this.pokeService = pokeService;
    }

    @GetMapping("/{name}")
    public PokemonResponse getPokemon(@PathVariable String name) {
        return pokeService.getPokemon(name);

    }

    @GetMapping("/random")
    public PokemonResponse getRandomPokemon() {
        return pokeService.getRandomPokemon();
    }

    @GetMapping("/type/{type}")
    public List<TypePokemonResponse> getByType(@PathVariable String type) {
        return pokeService.getPokemonByType(type);
    }

    @GetMapping("/compare/{pokemon1}/{pokemon2}")
    public ComparisonResponse compare(@PathVariable String pokemon1,
                                      @PathVariable String pokemon2) {
        return pokeService.comparePokemon(pokemon1, pokemon2);
    }


}
