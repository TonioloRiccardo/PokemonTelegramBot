package org.telegram_bot.api.records.finals;

import org.apache.commons.lang3.StringUtils;
import org.telegram_bot.api.records.response.GenerationResponse.Generation;
import org.telegram_bot.api.records.response.PokemonResponse.Sprites;
import org.telegram_bot.api.records.response.PokemonResponse.Stats;
import org.telegram_bot.api.records.response.PokemonResponse.Types;
import org.telegram_bot.api.records.response.SpeciesResponse.FlavorTextEntry;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record Pokemon(int id, String name, List<Types> types, Generation generation, BufferedImage sprite, Descriptions descriptions, Map<String, Integer> stats) {
    @Override
    public String toString() {

        String sTypes =
                types.size() <= 1 ?
                        "Tipo: " + types.get(0).toString() + " " + getTypesEmojis():
                        "Tipo: " + types.get(0).toString() + " - " + types.get(1).toString() + " " + getTypesEmojis() ;

        return StringUtils.capitalize(name) + " #" + id + "\n\n"
                + generation.toString() + "\n\n"
                + sTypes
                + "\n\n"
                + descriptions.getRandomDescription();
    }

    public String getTypesEmojis() {
        String s = "";
        for(Types type : types) {
            s+=type.getEmoji();
        }
        return s;
    }

    public List<ElementType> getTypes() {
        ArrayList<ElementType> types = new ArrayList<>();

        for(Types type : this.types) {
            types.add(type.getType());
        }

        return types;
    }

    public int getStat(String stat) {
        return stats.get(stat);
    }
}
