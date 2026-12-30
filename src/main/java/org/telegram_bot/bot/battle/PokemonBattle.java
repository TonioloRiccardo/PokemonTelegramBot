package org.telegram_bot.bot.battle;

import org.apache.commons.lang3.StringUtils;
import org.telegram_bot.api.records.finals.BaseStats;
import org.telegram_bot.api.records.finals.ElementType;
import org.telegram_bot.api.records.finals.Pokemon;

import java.awt.image.BufferedImage;
import java.util.List;

public class PokemonBattle {
    private int id;
    private String name;
    private List<ElementType> types;

    private BufferedImage sprite;

    private int hpDefault;
    private int attackDefault;
    private int speedDefault;
    private int defenseDefault;
    private int specialAttackDefault;
    private int specialDefenseDefault;

    private int currentHp;

    public int getId() {
        return id;
    }

    public String getName() {
        return StringUtils.capitalize(name);
    }

    public List<ElementType> getTypes() {
        return types;
    }

    public BufferedImage getSprite() { return sprite; }

    public int getHpDefault() {
        return hpDefault;
    }

    public int getAttackDefault() {
        return attackDefault;
    }

    public int getSpeedDefault() {
        return speedDefault;
    }

    public int getDefenseDefault() {
        return defenseDefault;
    }

    public int getSpecialAttackDefault() {
        return specialAttackDefault;
    }

    public int getSpecialDefenseDefault() {
        return specialDefenseDefault;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public boolean isAlive() {
        return getCurrentHp() > 0;
    }

    private PokemonBattle() {}

    public static PokemonBattle fromPokemon(Pokemon pokemon) {
        if(pokemon.id() == -1) return null;

        PokemonBattle pokemonBattle = new PokemonBattle();

        pokemonBattle.id = pokemon.id();
        pokemonBattle.name = pokemon.name();
        pokemonBattle.types = pokemon.getTypes();

        pokemonBattle.sprite = pokemon.sprite();

        pokemonBattle.hpDefault = pokemon.getStat(BaseStats.HP);
        pokemonBattle.attackDefault = pokemon.getStat(BaseStats.ATTACK);
        pokemonBattle.speedDefault = pokemon.getStat(BaseStats.SPEED);
        pokemonBattle.defenseDefault = pokemon.getStat(BaseStats.DEFENSE);
        pokemonBattle.specialAttackDefault = pokemon.getStat(BaseStats.SPECIAL_ATTACK);
        pokemonBattle.specialDefenseDefault = pokemon.getStat(BaseStats.SPECIAL_DEFENSE);

        pokemonBattle.currentHp = pokemonBattle.getHpDefault();

        return pokemonBattle;
    }

    public String getTypesEmojis() {
        String s = "";
        for(ElementType type : types) {
            s+=type.getEmoji();
        }
        return s;
    }

    public boolean takeDamage(int amount) {
        currentHp -= amount;
        return isAlive();
    }
}
