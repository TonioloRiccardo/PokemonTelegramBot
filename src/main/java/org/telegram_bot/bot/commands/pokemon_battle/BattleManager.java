package org.telegram_bot.bot.commands.pokemon_battle;

import org.telegram_bot.database.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BattleManager {
    private static BattleManager instance;

    public static BattleManager getInstance() {
        if(instance == null)
            instance = new BattleManager();
        return instance;
    }

    public BattleManager() {
    }

    private Map<Long, BattleSession> activeBattles = new ConcurrentHashMap<>();

    public BattleSession startBattle(User user1, User user2) {
        BattleSession session = new BattleSession(user1, user2);
        activeBattles.put(user1.getUserId(), session);
        activeBattles.put(user2.getUserId(), session);

        return session;
    }

    public BattleSession getBattle(long userId) {
        return activeBattles.get(userId);
    }

    public void endBattle(BattleSession session) {
        activeBattles.remove(session.user1.getUserId());
        activeBattles.remove(session.user2.getUserId());
    }
}
