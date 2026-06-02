package org.example.pokemonapi_recapproject.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "favorites")
public class Favorite {

    @Id
    private String id;          // UUID maybe?

    private String pokemonId;   // String
    private String nickname;
    private String pokemonName;
    private String pictureUrl;
    private int height;
    private int weight;
    private List<String> types;
}