package org.telegram_bot.bot.commands.pokemon_battle;

import org.telegram_bot.database.User;

import java.util.ArrayList;
import java.util.List;

public class BattleSession {
    public final User user1;
    public final User user2;

    private List<PokemonBattle> team1;
    private List<PokemonBattle> team2;

    private int activePokemonIndex1;
    private int activePokemonIndex2;

    public int getActivePokemonIndex1() {
        return activePokemonIndex1;
    }

    public void setActivePokemonIndex1(int activePokemonIndex1) {
        this.activePokemonIndex1 = activePokemonIndex1;
    }

    public int getActivePokemonIndex2() {
        return activePokemonIndex2;
    }

    public void setActivePokemonIndex2(int activePokemonIndex2) {
        this.activePokemonIndex2 = activePokemonIndex2;
    }

    public PokemonBattle getActivePokemon1() {
        return this.team1.get(this.activePokemonIndex1);
    }

    public PokemonBattle getActivePokemon2() {
        return this.team2.get(this.activePokemonIndex2);
    }

    // True = user1; False = user2
    private boolean turn = true;

    public User getActivePlayer() {
        if(turn) {
            return user1;
        } else {
            return user2;
        }
    }

    public void changeTurn() {
        this.turn = !this.turn;
    }

    public void setActivePlayer(int player) {
        if(player == 1) {
            this.turn = true;
        } else if(player == 2) {
            this.turn = false;
        }
    }

    public BattleSession(User user1, User user2) {
        this.user1 = user1;
        this.user2 = user2;

        user1.loadTeam();
        user2.loadTeam();

        team1 = new ArrayList<>();
        team2 = new ArrayList<>();

        for(int i = 0; i < 6; i++) {
             team1.add(PokemonBattle.fromPokemon(user1.getTeam().get(i)));
             team2.add(PokemonBattle.fromPokemon(user2.getTeam().get(i)));
        }

    }
}
