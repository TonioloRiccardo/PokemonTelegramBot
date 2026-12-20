package org.telegram_bot.records;

import org.telegram_bot.records.GenerationResponse.Generation;
import org.telegram_bot.records.PokemonResponse.Sprites;
import org.telegram_bot.records.PokemonResponse.Types;

import java.util.List;

public record Pokemon(int id, String name, List<Types> types, Generation generation, Sprites sprites) {
    @Override
    public String toString() {

        String sTypes = types.size() <= 1 ? "Tipo: \n" : "Tipi: \n" ;

        for (int i = 0; i < types.size(); i++) {
            sTypes += "\t - " + types.get(i).toString();
        }

        return name + " #" + id + "\n\n"
                + generation.toString() + "\n\n"
                + sTypes;
    }
}
