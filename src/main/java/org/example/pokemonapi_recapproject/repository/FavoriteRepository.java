package org.example.pokemonapi_recapproject.repository;

import org.example.pokemonapi_recapproject.model.Favorite;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FavoriteRepository extends MongoRepository<Favorite, String> {

    List<Favorite> findByPokemonNameContainingIgnoreCaseOrNicknameContainingIgnoreCase(
            String pokemonName, String nickname);
}