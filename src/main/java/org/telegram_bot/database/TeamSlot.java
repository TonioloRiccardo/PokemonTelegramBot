package org.telegram_bot.database;

import org.telegram_bot.api.records.finals.ElementType;

import java.sql.ResultSet;
import java.sql.SQLException;

public record TeamSlot(long user_id, int team_position, int pokemon_id, String pokemon_name) {

    public static TeamSlot fromSet(ResultSet set) throws SQLException {
        if(!set.next())
            return null;

        return new TeamSlot(
                set.getLong("user_id"),
                set.getInt("team_position"),
                set.getInt("pokemon_id"),
                set.getString("pokemon_name")
        );
    }
}
