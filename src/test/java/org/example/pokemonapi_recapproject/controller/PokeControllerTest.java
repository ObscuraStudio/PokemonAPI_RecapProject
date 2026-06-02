package org.example.pokemonapi_recapproject.controller;

import org.example.pokemonapi_recapproject.dto.PokemonResponse;
import org.example.pokemonapi_recapproject.exception.PokemonNotFoundException;
import org.example.pokemonapi_recapproject.service.PokeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer integration tests for PokeController (GET /api/pokemon/{name}).
 * Service is mocked; this verifies routing, JSON serialization, and that a
 * PokemonNotFoundException is mapped to 404 by the @RestControllerAdvice.
 */
@WebMvcTest(PokeController.class)
class PokeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokeService pokeService;

    @Test
    void getPokemon_whenFound_returnsMappedResponse() throws Exception {
        PokemonResponse response = new PokemonResponse(
                25, "pikachu", "https://img.example.com/25.png", 4, 60, List.of("electric"));
        when(pokeService.getPokemon("pikachu")).thenReturn(response);

        mockMvc.perform(get("/api/pokemon/pikachu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pokemonId").value(25))
                .andExpect(jsonPath("$.pokemonName").value("pikachu"))
                .andExpect(jsonPath("$.pictureUrl").value("https://img.example.com/25.png"))
                .andExpect(jsonPath("$.height").value(4))
                .andExpect(jsonPath("$.weight").value(60))
                .andExpect(jsonPath("$.types[0]").value("electric"));
    }

    @Test
    void getPokemon_whenMissing_returns404WithErrorBody() throws Exception {
        when(pokeService.getPokemon("missingno"))
                .thenThrow(new PokemonNotFoundException("missingno"));

        mockMvc.perform(get("/api/pokemon/missingno"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("missingno")))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
