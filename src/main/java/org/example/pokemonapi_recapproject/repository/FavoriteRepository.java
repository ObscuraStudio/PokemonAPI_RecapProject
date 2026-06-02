package org.example.pokemonapi_recapproject.repository;

import org.example.pokemonapi_recapproject.model.Favorite;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FavoriteRepository extends MongoRepository<Favorite, String> {
}