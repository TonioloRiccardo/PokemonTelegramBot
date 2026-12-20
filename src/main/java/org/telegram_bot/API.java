package org.telegram_bot;

import com.google.gson.Gson;
import org.telegram_bot.records.GenerationResponse.Generation;
import org.telegram_bot.records.Pokemon;
import org.telegram_bot.records.PokemonResponse.PokemonResponse;
import org.telegram_bot.records.SpeciesResponse.SpeciesResponse;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final String BASE_URL = "https://pokeapi.co/api/v2/";
    private HttpClient client;

    public API() {
        this.client = HttpClient.newHttpClient();
    }

    public Pokemon getPokemonByName(String name) throws InterruptedException, URISyntaxException, IOException {

        long requestStart = System.nanoTime();

        PokemonResponse pokemonResponse = apiPokemonRequest(name);

        SpeciesResponse speciesResponse = apiSpeciesRequest(name);

        Generation generationResponse = apiGenerationRequest(speciesResponse.generation().name());

        long requestEnd = System.nanoTime();
        long elapsedTime = (requestEnd - requestStart) / 1_000_000;
        IO.println("Request time: " + elapsedTime + " ms");

        return new Pokemon(
                pokemonResponse.id(),
                pokemonResponse.name(),
                pokemonResponse.types(),
                generationResponse,
                pokemonResponse.sprites()
        );
    }

    private String makeApiCall(String apiDestination, String requestedName) throws URISyntaxException, IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(new URI(BASE_URL + apiDestination + requestedName))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() != 200)
            throw new RuntimeException("Error " + response.statusCode() + "\n");

        return response.body();
    }

    private PokemonResponse apiPokemonRequest(String pokemonName) throws URISyntaxException, IOException, InterruptedException {
        Gson gson = new Gson();
        return gson.fromJson(makeApiCall("pokemon/", pokemonName), PokemonResponse.class);
    }

    private SpeciesResponse apiSpeciesRequest(String pokemonName) throws URISyntaxException, IOException, InterruptedException {
        Gson gson = new Gson();
        return  gson.fromJson(makeApiCall("pokemon-species/", pokemonName), SpeciesResponse.class);
    }

    private Generation apiGenerationRequest(String genName) throws URISyntaxException, IOException, InterruptedException {
        Gson gson = new Gson();
        return gson.fromJson(makeApiCall("generation/", genName), Generation.class);
    }
}
