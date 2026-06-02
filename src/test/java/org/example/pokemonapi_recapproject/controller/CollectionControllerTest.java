package org.example.pokemonapi_recapproject.controller;

import org.example.pokemonapi_recapproject.dto.NicknameUpdateRequest;
import org.example.pokemonapi_recapproject.exception.CollectionEntryNotFoundException;
import org.example.pokemonapi_recapproject.model.Favorite;
import org.example.pokemonapi_recapproject.service.PokeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer integration tests for CollectionController.
 *
 * @WebMvcTest spins up the Spring MVC stack (dispatcher, Jackson, Bean Validation,
 * and the @RestControllerAdvice) but NOT the service/data layer, so PokeService is
 * replaced by a Mockito mock. This exercises the full HTTP request/response cycle:
 * routing, JSON (de)serialization, validation, and exception-to-status mapping.
 */
@WebMvcTest(CollectionController.class)
class CollectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokeService pokeService;

    private Favorite sampleFavorite() {
        return new Favorite("id-1", "25", "My Starter", "pikachu",
                "https://img.example.com/25.png", 4, 60, List.of("electric"));
    }

    // ---------- POST /api/collection ----------

    @Test
    void addFavorite_returnsCreatedFavorite() throws Exception {
        when(pokeService.createFavorite(any())).thenReturn(sampleFavorite());

        mockMvc.perform(post("/api/collection")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "pokemonName": "pikachu", "nickname": "My Starter" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"))
                .andExpect(jsonPath("$.pokemonId").value("25"))
                .andExpect(jsonPath("$.nickname").value("My Starter"))
                .andExpect(jsonPath("$.types[0]").value("electric"));
    }

    @Test
    void addFavorite_withBlankFields_returns400AndDoesNotCallService() throws Exception {
        String invalidBody = """
                { "pokemonName": "", "nickname": "" }
                """;

        mockMvc.perform(post("/api/collection")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        verify(pokeService, never()).createFavorite(any());
    }

    // ---------- GET /api/collection ----------

    @Test
    void getAllFavorites_returnsList() throws Exception {
        when(pokeService.getAllFavorites()).thenReturn(List.of(sampleFavorite()));

        mockMvc.perform(get("/api/collection"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nickname").value("My Starter"));
    }

    // ---------- GET /api/collection/{id} ----------

    @Test
    void getFavorite_whenFound_returnsFavorite() throws Exception {
        when(pokeService.getFavoriteById("id-1")).thenReturn(sampleFavorite());

        mockMvc.perform(get("/api/collection/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"));
    }

    @Test
    void getFavorite_whenMissing_returns404WithErrorBody() throws Exception {
        when(pokeService.getFavoriteById("nope"))
                .thenThrow(new CollectionEntryNotFoundException("nope"));

        mockMvc.perform(get("/api/collection/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("nope")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ---------- PUT /api/collection/{id} ----------

    @Test
    void updateFavorite_returnsUpdatedFavorite() throws Exception {
        Favorite updated = new Favorite("id-1", "25", "Arena Champion", "pikachu",
                "https://img.example.com/25.png", 4, 60, List.of("electric"));
        when(pokeService.updateNickname(eq("id-1"), any(NicknameUpdateRequest.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/collection/id-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nickname": "Arena Champion" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("Arena Champion"));
    }

    @Test
    void updateFavorite_withBlankNickname_returns400() throws Exception {
        mockMvc.perform(put("/api/collection/id-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nickname": "" }
                                """))
                .andExpect(status().isBadRequest());

        verify(pokeService, never()).updateNickname(any(), any());
    }

    @Test
    void updateFavorite_whenMissing_returns404() throws Exception {
        when(pokeService.updateNickname(eq("nope"), any(NicknameUpdateRequest.class)))
                .thenThrow(new CollectionEntryNotFoundException("nope"));

        mockMvc.perform(put("/api/collection/nope")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nickname": "Arena Champion" }
                                """))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE /api/collection/{id} ----------

    @Test
    void deleteFavorite_whenPresent_returns200() throws Exception {
        mockMvc.perform(delete("/api/collection/id-1"))
                .andExpect(status().isOk());

        verify(pokeService).deleteFavoriteById("id-1");
    }

    @Test
    void deleteFavorite_whenMissing_returns404() throws Exception {
        doThrow(new CollectionEntryNotFoundException("nope"))
                .when(pokeService).deleteFavoriteById("nope");

        mockMvc.perform(delete("/api/collection/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }
}
