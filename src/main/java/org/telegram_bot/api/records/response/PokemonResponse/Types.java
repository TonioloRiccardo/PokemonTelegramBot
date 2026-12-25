package org.telegram_bot.api.records.response.PokemonResponse;

import org.telegram_bot.api.records.finals.ElementType;

public record Types(int slot, Type type) {
    @Override
    public String toString() {
        return type.toString();
    }

    public String toString(boolean extended) {
        if(extended)
            return "Slot " + slot + ": " + getEmoji() + " " + type.toString() + "\n";
        return toString();
    }

    public String getEmoji() {
        return type.getEmoji();
    }

    public ElementType getType() {
        return type.getType();
    }
}
