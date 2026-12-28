package org.telegram_bot.api.records.response.PokemonResponse;

import java.util.List;

public record PokemonResponse(List<Types> types, Sprites sprites, List<Stats> stats) {
}
