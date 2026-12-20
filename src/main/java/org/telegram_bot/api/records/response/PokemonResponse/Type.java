package org.telegram_bot.api.records.response.PokemonResponse;

import org.telegram_bot.api.records.finals.ElementType;

public record Type(String name) {
    @Override
    public String toString() {
        return ElementType.valueOf(name.toUpperCase()).getItalianName();
    }
}
