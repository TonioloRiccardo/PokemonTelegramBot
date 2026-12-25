package org.telegram_bot.api.records.response.PokemonResponse;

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
}
