package org.telegram_bot.records.PokemonResponse;

public record Types(int slot, Type type) {
    @Override
    public String toString() {
        return "Slot " + slot + ": " + type.name() + "\n";
    }
}
