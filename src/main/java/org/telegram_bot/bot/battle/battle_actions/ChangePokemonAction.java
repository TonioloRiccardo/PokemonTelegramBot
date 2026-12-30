package org.telegram_bot.bot.battle.battle_actions;

import org.telegram_bot.bot.battle.BattleAction;
import org.telegram_bot.bot.battle.BattleSession;

public class ChangePokemonAction extends BattleAction {
    public int newPokemonPosition;

    public ChangePokemonAction(long actionUserId, BattleSession session, int newPokemonPosition) {
        super(actionUserId, session);
        this.newPokemonPosition = newPokemonPosition;
    }

    @Override
    public void run() {
        session.setCurrentActivePokemonIndex(actionUserId, newPokemonPosition);
    }
}
