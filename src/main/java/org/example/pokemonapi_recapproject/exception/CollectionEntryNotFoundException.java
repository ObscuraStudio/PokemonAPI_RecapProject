package org.example.pokemonapi_recapproject.exception;

public class CollectionEntryNotFoundException extends RuntimeException {
    public CollectionEntryNotFoundException(String id) {
        super("Favorite not found with id: " + id);
    }
}
