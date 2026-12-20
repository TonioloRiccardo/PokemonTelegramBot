package org.telegram_bot.api.records.response.PokemonResponse;

import java.util.List;

public record PokemonResponse(int id, String name, List<Types> types, Sprites sprites) {
}
