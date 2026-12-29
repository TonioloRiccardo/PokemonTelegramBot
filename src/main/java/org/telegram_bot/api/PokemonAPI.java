package org.telegram_bot.api;

import com.google.gson.Gson;
import org.telegram_bot.api.records.finals.BaseStats;
import org.telegram_bot.api.records.finals.Descriptions;
import org.telegram_bot.api.records.response.GenerationResponse.Generation;
import org.telegram_bot.api.records.finals.Pokemon;
import org.telegram_bot.api.records.response.PokemonResponse.PokemonResponse;
import org.telegram_bot.api.records.response.SpeciesResponse.SpeciesResponse;
import org.telegram_bot.api.utils.LoggerApi;
import org.telegram_bot.database.TeamSlot;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.concurrent.*;

public class PokemonAPI {
    private static PokemonAPI instance;

    public static PokemonAPI getInstance() {
        if(instance == null) {
            instance = new PokemonAPI();
        }
        return instance;
    }

    private final String BASE_URL = "https://pokeapi.co/api/v2/";
    private HttpClient client;
    ExecutorService threadPool = Executors.newVirtualThreadPerTaskExecutor();

    private static final int MAX_POKEMON_CACHE = 50 * 2; // 50 Pokémon (nome + id)

    private final Map<String, Pokemon> cache = Collections.synchronizedMap(
            new LinkedHashMap<>(16, 0.75f, true) { // true = ordina per ultimo accesso (LRU)
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Pokemon> eldest) {
                    return size() > MAX_POKEMON_CACHE;
                }
            }
    );

    private static Gson gson = new Gson();

    private PokemonAPI() {
        this.client = HttpClient.newHttpClient();
    }

    public Pokemon getPokemonByName(String name) throws InterruptedException, URISyntaxException, IOException, ExecutionException {

        long requestStart = System.nanoTime();

        String key = name.trim().toLowerCase();

        Pokemon cached = cache.get(key);
        if (cached != null) {

            long requestEnd = System.nanoTime();
            long elapsedTime = (requestEnd - requestStart) / 1_000_000;

            LoggerApi.cacheHit(key);

            return cached;
        }

        Future<SpeciesResponse> _fSpeciesResponse = threadPool.submit(apiSpeciesRequest(key));

        SpeciesResponse speciesResponse = _fSpeciesResponse.get();

        Future<PokemonResponse> _fPokemonResponse = threadPool.submit(apiPokemonRequest(speciesResponse.id()));
        Future<Generation> _fGenerationResponse = threadPool.submit(
                apiGenerationRequest(speciesResponse.generation().name())
        );

        PokemonResponse pokemonResponse = _fPokemonResponse.get();
        String spriteUrl = pokemonResponse.sprites().other().home().front_default();
        Future<BufferedImage> fPokemonSprite =  threadPool.submit(loadSprite(spriteUrl));

        Generation generationResponse = _fGenerationResponse.get();
        BufferedImage bufferedImage = fPokemonSprite.get();

        Pokemon pokemon = new Pokemon(
                speciesResponse.id(),
                speciesResponse.name(),
                pokemonResponse.types(),
                generationResponse,
                bufferedImage,
                new Descriptions(speciesResponse.getItalianDescriptions()),
                BaseStats.statsFromResponse(pokemonResponse.stats())
        );

        // Salva sia per nome che per id
        cache.put(speciesResponse.name().toLowerCase(), pokemon);
        cache.put(String.valueOf(speciesResponse.id()), pokemon);

        long requestEnd = System.nanoTime();
        long elapsedTime = (requestEnd - requestStart) / 1_000_000;

        LoggerApi.request(pokemon.name(), elapsedTime);

        return pokemon;
    }

    public List<Pokemon> getPokemonsParallel(List<TeamSlot> team) {
        List<Integer> ids = team.stream()
                .map(TeamSlot::pokemon_id)
                .toList();

        return getPokemonsParallelByIDs(ids);
    }

    public List<Pokemon> getPokemonsParallelRandom() {
        ArrayList<Integer> ids = new ArrayList<>();
        Random r = new Random();

        for(int i = 0; i < 6; i++)
            ids.add(r.nextInt(1, 1026));

        return getPokemonsParallelByIDs(ids);
    }

    public List<Pokemon> getPokemonsParallelByIDs(List<Integer> pokemonIds) {
        List<Future<Pokemon>> futures = new ArrayList<>();

        for (int id : pokemonIds) {
            if (id == -1) {
                futures.add(null);
                continue;
            }
            futures.add(threadPool.submit(() -> getPokemonByName(String.valueOf(id))));
        }

        List<Pokemon> result = new ArrayList<>(futures.size());
        for (Future<Pokemon> f : futures) {
            if (f == null) {
                result.add(null);
                continue;
            }
            try {
                result.add(f.get());
            } catch (Exception e) {
                result.add(null); // Fallback se l'API fallisce per uno slot
            }
        }
        return result;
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

    private Callable<SpeciesResponse> apiSpeciesRequest(String pokemonName) throws URISyntaxException, IOException, InterruptedException {
        return () -> gson.fromJson(makeApiCall("pokemon-species/", pokemonName), SpeciesResponse.class);
    }

    private Callable<PokemonResponse> apiPokemonRequest(int pokemonId) throws URISyntaxException, IOException, InterruptedException {
        return () -> gson.fromJson(makeApiCall("pokemon/", String.valueOf(pokemonId)), PokemonResponse.class);
    }

    private Callable<Generation> apiGenerationRequest(String genName) throws URISyntaxException, IOException, InterruptedException {
        return () -> gson.fromJson(makeApiCall("generation/", genName), Generation.class);
    }

    private static Callable<BufferedImage> loadSprite(String url) throws URISyntaxException, IOException, InterruptedException {
        return () -> ImageIO.read(URI.create(url).toURL());
    }

    public void shutdown() {
        threadPool.shutdown();
    }
}
