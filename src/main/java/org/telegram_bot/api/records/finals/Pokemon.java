package org.telegram_bot.api.records.finals;

import org.apache.commons.lang3.StringUtils;
import org.telegram_bot.api.records.response.GenerationResponse.Generation;
import org.telegram_bot.api.records.response.PokemonResponse.Sprites;
import org.telegram_bot.api.records.response.PokemonResponse.Types;
import org.telegram_bot.api.records.response.SpeciesResponse.FlavorTextEntry;

import java.util.List;

public record Pokemon(int id, String name, List<Types> types, Generation generation, String sprite_url, Descriptions descriptions) {
    @Override
    public String toString() {

        String sTypes =
                types.size() <= 1 ?
                        "Tipo: " + types.get(0).toString() :
                        "Tipo: " + types.get(0).toString() + " - " + types.get(1).toString() ;

        return StringUtils.capitalize(name) + " #" + id + "\n\n"
                + generation.toString() + "\n\n"
                + sTypes
                + "\n\n"
                + descriptions.getRandomDescription();
    }
}
