package org.telegram_bot.bot.battle;

import org.telegram_bot.database.User;

public abstract class BattleAction {
    public final long actionUserId;

    public final BattleSession session;

    public BattleAction(long actionUserId, BattleSession session) {
        this.actionUserId = actionUserId;
        this.session = session;
    }

    public abstract void run();
}
