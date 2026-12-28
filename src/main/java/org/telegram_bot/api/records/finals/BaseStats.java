package org.telegram_bot.api.records.finals;

import org.telegram_bot.api.records.response.PokemonResponse.Stats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BaseStats {
    public static final String HP = "hp";
    public static final String ATTACK = "attack";
    public static final String DEFENSE = "defense";
    public static final String SPECIAL_ATTACK = "special-attack";
    public static final String SPECIAL_DEFENSE = "special-defense";
    public static final String SPEED = "speed";

    public static Map<String, Integer> statsFromResponse(List<Stats> stats) {
        Map<String, Integer> map = new HashMap<>();

        for (Stats stat: stats) {
            map.put(stat.stat().name(), stat.base_stat());
        }

        return map;
    }
}
