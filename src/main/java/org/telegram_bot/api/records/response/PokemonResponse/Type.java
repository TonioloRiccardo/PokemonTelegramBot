package org.telegram_bot.api.records.response.PokemonResponse;

import org.telegram_bot.api.records.finals.ElementType;

public record Type(String name) {
    @Override
    public String toString() {
        return getType().getItalianName();
    }

    public ElementType getType() {
        return ElementType.valueOf(name.toUpperCase());
    }

    public String getEmoji() {
        return getType().getEmoji();
    }
}
