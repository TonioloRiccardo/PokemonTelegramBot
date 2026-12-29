package org.telegram_bot.database;

import org.telegram_bot.api.PokemonAPI;
import org.telegram_bot.api.records.finals.Pokemon;
import org.telegram_bot.bot.helpers.BotHelper;
import org.telegram_bot.database.utils.LoggerDb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class User {
    private Long userId;
    private String username;
    private boolean battlesEnabled;

    public User(Long userId, String username, boolean battlesEnabled) {
        this.userId = userId;
        this.username = username;
        this.battlesEnabled = battlesEnabled;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public boolean areBattlesEnabled() {
        return battlesEnabled;
    }

    public static User fromSet(ResultSet set) throws SQLException {
        if (!set.next()) return null;
        return new User(
                set.getLong("user_id"),
                set.getString("username"),
                set.getBoolean("battles_enabled")
        );
    }

    private List<Pokemon> team;

    public List<Pokemon> getTeam() {
        return team;
    }

    public List<Pokemon> loadTeam() {
        ArrayList<TeamSlot> teamSlots = null;
        try {
            teamSlots = Database.getInstance().getUserPersonalTeam(userId);
        } catch (SQLException e) {
            LoggerDb.error("Impossibile recuperare il team", e);
        }
        team = PokemonAPI.getInstance().getPokemonsParallel(teamSlots);

        return getTeam();
    }

    public ArrayList<User> getFriendList() {
        return null;
    }
}
