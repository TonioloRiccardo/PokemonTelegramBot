package org.telegram_bot.bot.battle;

import org.telegram_bot.bot.battle.battle_actions.ChangePokemonAction;
import org.telegram_bot.database.User;

import java.util.ArrayList;
import java.util.List;

public class BattleSession {
    public final User player1;
    public final User player2;

    public User getCurrentUser(long userId) {
        if(userId == player1.getUserId())
            return player1;
        else if(userId == player2.getUserId())
            return player2;
        else
            return null;
    }

    public User getOtherUser(long userId) {
        if(userId == player1.getUserId())
            return player2;
        else
            return player1;
    }

    private Integer messageId1;
    private Integer messageId2;

    public void setMessageId1(Integer messageId1) {
        this.messageId1 = messageId1;
    }

    public void setMessageId2(Integer messageId2) {
        this.messageId2 = messageId2;
    }

    public Integer getCurrentMessageId(long userId) {
        if(userId == player1.getUserId())
            return messageId1;
        else if(userId == player2.getUserId())
            return messageId2;
        else return -1;
    }

    private List<PokemonBattle> team1;
    private List<PokemonBattle> team2;

    public List<PokemonBattle> getCurrentPokemonTeam(long userId) {
        if(userId == player1.getUserId())
            return team1;
        else if(userId == player2.getUserId())
            return team2;
        else return null;
    }

    private int activePokemonIndex1;
    private int activePokemonIndex2;

    public PokemonBattle getActivePokemon1() {
        return this.team1.get(activePokemonIndex1);
    }

    public PokemonBattle getActivePokemon2() {
        return this.team2.get(activePokemonIndex2);
    }

    public PokemonBattle getCurrentActivePokemon(long userId) {
        if(userId == player1.getUserId())
            return getActivePokemon1();
        else if(userId == player2.getUserId())
            return getActivePokemon2();
        else return null;
    }

    public PokemonBattle getOtherActivePokemon(long userId) {
        if(userId == player1.getUserId())
            return getActivePokemon2();
        else if(userId == player2.getUserId())
            return getActivePokemon1();
        else return null;
    }

    public void setCurrentActivePokemonIndex(long userId, int index) {
        if(userId == player1.getUserId())
            activePokemonIndex1 = index;
        else if(userId == player2.getUserId())
            activePokemonIndex2 = index;
    }

    public void attack(long attackerUserId, int moveIndex) {
        PokemonBattle attacker = getCurrentActivePokemon(attackerUserId);
        PokemonBattle defender = getOtherActivePokemon(attackerUserId);

        defender.takeDamage(attacker.getAttackDefault());
    }

    public BattleSession(User user1, User player2) {
        this.player1 = user1;
        this.player2 = player2;

        user1.loadTeam();
        player2.loadTeam();

        team1 = new ArrayList<>();
        team2 = new ArrayList<>();

        for(int i = 0; i < 6; i++) {
             team1.add(PokemonBattle.fromPokemon(user1.getTeam().get(i)));
             team2.add(PokemonBattle.fromPokemon(player2.getTeam().get(i)));
        }

    }

    public TurnResult getTurnState(long userId) {
        if (userId != player1.getUserId() && userId != player2.getUserId()) {
            return TurnResult.INVALID_PLAYER;
        }

        if (actionP1 != null && actionP2 != null) {
            return TurnResult.TURN_COMPLETED;
        }

        boolean viewerChose = (userId == player1.getUserId()) ? actionP1 != null : actionP2 != null;
        return viewerChose ? TurnResult.WAITING_OPPONENT : TurnResult.WAITING;
    }

    private BattleAction actionP1 = null;
    private BattleAction actionP2 = null;

    public synchronized TurnResult submitAction(long userId, BattleAction action) {
        if (userId == player1.getUserId()) {
            if (actionP1 != null)
                return TurnResult.ALREADY_CHOSEN;
            actionP1 = action;
        } else if (userId == player2.getUserId()) {
            if (actionP2 != null)
                return TurnResult.ALREADY_CHOSEN;
            actionP2 = action;
        } else {
            return TurnResult.INVALID_PLAYER;
        }

        // Se manca ancora l'altro giocatore
        if (actionP1 == null || actionP2 == null) {
            return TurnResult.WAITING_OPPONENT;
        }

        // Entrambi hanno scelto
        runTurn();

        return TurnResult.TURN_COMPLETED;
    }

    private void runTurn() {
        if(actionP1 instanceof ChangePokemonAction) {
            actionP1.run();
            actionP1 = null;
        }

        if(actionP2 instanceof ChangePokemonAction) {
            actionP2.run();
            actionP2 = null;
        }

        if(actionP1 == null && actionP2 == null) return;

        if(getActivePokemon1().getSpeedDefault() > getActivePokemon2().getSpeedDefault()) {
            actionP1.run();
            actionP2.run();
            actionP1 = null;
            actionP2 = null;
        }
        else {
            actionP2.run();
            actionP1.run();
            actionP1 = null;
            actionP2 = null;
        }
    }
}

