package org.example.pokemonapi_recapproject.controller;


import org.example.pokemonapi_recapproject.dto.PokemonResponse;
import org.example.pokemonapi_recapproject.service.PokeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/pokemon")
public class PokeController {

    private final PokeService pokeService;

    public PokeController(PokeService pokeService) {
        this.pokeService = pokeService;
    }

    @GetMapping("/{name}")
    public PokemonResponse getPokemon(@PathVariable String name) {
        return pokeService.getPokemon(name);

    }

}
