package org.telegram_bot.records.PokemonResponse;

import org.telegram_bot.records.SpeciesResponse.Generation;

import java.util.List;

public record PokemonResponse(int id, String name, List<Types> types, Sprites sprites) {
}
