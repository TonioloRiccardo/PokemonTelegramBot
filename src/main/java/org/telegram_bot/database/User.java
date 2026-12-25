package org.telegram_bot.database;

import org.telegram_bot.api.records.finals.Pokemon;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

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

    private Pokemon[] team;

    public Pokemon[] getTeam() {
        return team;
    }

    public ArrayList<User> getFriendList() {
        return null;
    }
}
