package org.telegram_bot.bot.battle.battle_actions;

import org.telegram_bot.bot.battle.BattleAction;
import org.telegram_bot.bot.battle.BattleSession;

public class AttackAction extends BattleAction {
    public int attackIndex;

    public AttackAction(long actionUserId, BattleSession session, int attackIndex) {
        super(actionUserId, session);
        this.attackIndex = attackIndex;
    }

    @Override
    public void run() {

    }
}
