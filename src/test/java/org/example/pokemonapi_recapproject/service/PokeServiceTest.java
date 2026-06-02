package org.example.pokemonapi_recapproject.service;

import org.example.pokemonapi_recapproject.dto.FavoriteRequest;
import org.example.pokemonapi_recapproject.dto.NicknameUpdateRequest;
import org.example.pokemonapi_recapproject.dto.PokemonResponse;
import org.example.pokemonapi_recapproject.exception.CollectionEntryNotFoundException;
import org.example.pokemonapi_recapproject.exception.PokemonNotFoundException;
import org.example.pokemonapi_recapproject.model.Favorite;
import org.example.pokemonapi_recapproject.repository.FavoriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Unit tests for PokeService.
 *
 * The external PokeAPI is faked with MockRestServiceServer (bound to the RestClient builder),
 * so no real network calls happen. The MongoDB repository is mocked with Mockito,
 * so no real database is needed.
 */
@ExtendWith(MockitoExtension.class)
class PokeServiceTest {

    private static final String BASE_URL = "https://pokeapi.co/api/v2";

    // Minimal slice of the real PokeAPI JSON for pikachu (only the fields we map).
    private static final String PIKACHU_JSON = """
            {
              "id": 25,
              "name": "pikachu",
              "height": 4,
              "weight": 60,
              "types": [
                { "slot": 1, "type": { "name": "electric" } }
              ],
              "sprites": {
                "other": {
                  "official-artwork": {
                    "front_default": "https://img.example.com/25.png"
                  }
                }
              }
            }
            """;

    @Mock
    private FavoriteRepository favoriteRepository;

    private PokeService pokeService;
    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        RestClient pokeApiClient = builder.build();
        pokeService = new PokeService(pokeApiClient, favoriteRepository);
    }

    // ---------- getPokemon ----------

    @Test
    void getPokemon_mapsExternalJsonToResponse() {
        mockServer.expect(requestTo(BASE_URL + "/pokemon/pikachu"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(PIKACHU_JSON, MediaType.APPLICATION_JSON));

        PokemonResponse response = pokeService.getPokemon("Pikachu"); // mixed case -> lowercased

        assertThat(response.pokemonId()).isEqualTo(25);
        assertThat(response.pokemonName()).isEqualTo("pikachu");
        assertThat(response.pictureUrl()).isEqualTo("https://img.example.com/25.png");
        assertThat(response.height()).isEqualTo(4);
        assertThat(response.weight()).isEqualTo(60);
        assertThat(response.types()).containsExactly("electric");
        mockServer.verify();
    }

    @Test
    void getPokemon_whenApiReturns404_throwsPokemonNotFound() {
        mockServer.expect(requestTo(BASE_URL + "/pokemon/missingno"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> pokeService.getPokemon("missingno"))
                .isInstanceOf(PokemonNotFoundException.class)
                .hasMessageContaining("missingno");
        mockServer.verify();
    }

    // ---------- createFavorite ----------

    @Test
    void createFavorite_fetchesApiAndPersistsFavorite() {
        mockServer.expect(requestTo(BASE_URL + "/pokemon/pikachu"))
                .andRespond(withSuccess(PIKACHU_JSON, MediaType.APPLICATION_JSON));
        when(favoriteRepository.save(any(Favorite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Favorite result = pokeService.createFavorite(new FavoriteRequest("pikachu", "My Starter"));

        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteRepository).save(captor.capture());
        Favorite saved = captor.getValue();

        assertThat(saved.getId()).isNotBlank();           // generated UUID
        assertThat(saved.getPokemonId()).isEqualTo("25"); // int -> String
        assertThat(saved.getNickname()).isEqualTo("My Starter");
        assertThat(saved.getPokemonName()).isEqualTo("pikachu");
        assertThat(saved.getPictureUrl()).isEqualTo("https://img.example.com/25.png");
        assertThat(saved.getHeight()).isEqualTo(4);
        assertThat(saved.getWeight()).isEqualTo(60);
        assertThat(saved.getTypes()).containsExactly("electric");

        assertThat(result).isSameAs(saved);
        mockServer.verify();
    }

    @Test
    void createFavorite_whenPokemonMissing_throwsAndDoesNotSave() {
        mockServer.expect(requestTo(BASE_URL + "/pokemon/missingno"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() ->
                pokeService.createFavorite(new FavoriteRequest("missingno", "nope")))
                .isInstanceOf(PokemonNotFoundException.class);

        verify(favoriteRepository, never()).save(any());
        mockServer.verify();
    }

    // ---------- getFavoriteById ----------

    @Test
    void getFavoriteById_whenPresent_returnsFavorite() {
        Favorite fav = sampleFavorite("abc");
        when(favoriteRepository.findById("abc")).thenReturn(Optional.of(fav));

        assertThat(pokeService.getFavoriteById("abc")).isSameAs(fav);
    }

    @Test
    void getFavoriteById_whenMissing_throwsCollectionEntryNotFound() {
        when(favoriteRepository.findById("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pokeService.getFavoriteById("nope"))
                .isInstanceOf(CollectionEntryNotFoundException.class)
                .hasMessageContaining("nope");
    }

    // ---------- getAllFavorites ----------

    @Test
    void getAllFavorites_returnsRepositoryContents() {
        List<Favorite> favorites = List.of(sampleFavorite("a"), sampleFavorite("b"));
        when(favoriteRepository.findAll()).thenReturn(favorites);

        assertThat(pokeService.getAllFavorites()).hasSize(2).isEqualTo(favorites);
    }

    // ---------- updateNickname ----------

    @Test
    void updateNickname_changesOnlyNickname() {
        Favorite existing = sampleFavorite("abc");
        when(favoriteRepository.findById("abc")).thenReturn(Optional.of(existing));
        when(favoriteRepository.save(any(Favorite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Favorite updated = pokeService.updateNickname("abc", new NicknameUpdateRequest("Arena Champion"));

        assertThat(updated.getNickname()).isEqualTo("Arena Champion");
        // Pokemon data must remain unchanged
        assertThat(updated.getPokemonName()).isEqualTo("pikachu");
        assertThat(updated.getPokemonId()).isEqualTo("25");
        assertThat(updated.getTypes()).containsExactly("electric");
        verify(favoriteRepository).save(existing);
    }

    @Test
    void updateNickname_whenMissing_throwsAndDoesNotSave() {
        when(favoriteRepository.findById("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                pokeService.updateNickname("nope", new NicknameUpdateRequest("x")))
                .isInstanceOf(CollectionEntryNotFoundException.class);

        verify(favoriteRepository, never()).save(any());
    }

    // ---------- deleteFavoriteById ----------

    @Test
    void deleteFavoriteById_whenPresent_deletes() {
        when(favoriteRepository.existsById("abc")).thenReturn(true);

        pokeService.deleteFavoriteById("abc");

        verify(favoriteRepository).deleteById("abc");
    }

    @Test
    void deleteFavoriteById_whenMissing_throwsAndDoesNotDelete() {
        when(favoriteRepository.existsById("nope")).thenReturn(false);

        assertThatThrownBy(() -> pokeService.deleteFavoriteById("nope"))
                .isInstanceOf(CollectionEntryNotFoundException.class);

        verify(favoriteRepository, never()).deleteById(any());
    }

    private Favorite sampleFavorite(String id) {
        return new Favorite(id, "25", "Pika", "pikachu",
                "https://img.example.com/25.png", 4, 60, List.of("electric"));
    }
}
