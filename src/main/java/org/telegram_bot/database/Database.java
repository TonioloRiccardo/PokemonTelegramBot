package org.telegram_bot.database;

import org.telegram_bot.database.utils.LoggerDb;

import java.sql.*;
import java.util.ArrayList;

public class Database {
    private static Database instance;

    private Connection connection;

    private Database() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:database.db");
        } catch (SQLException e) {
            System.err.println(e);
        }
    }

    public static Database getInstance() {
        if(instance == null)
            instance = new Database();

        return instance;
    }

//    public void addNewUser(User user) throws SQLException {
//        String sql = "INSERT INTO users (user_id, username, battles_enabled) VALUES (?, ?, ?)";
//
//        PreparedStatement query = connection.prepareStatement(sql);
//        query.setLong(1, user.getUserId());
//        query.setString(2, user.getUsername());
//        query.setBoolean(3, user.areBattlesEnabled());
//
//        query.execute();
//    }
//
//    public boolean existUser(long user_id) throws SQLException {
//        String sql = "SELECT EXISTS(SELECT 1 FROM users WHERE user_id = ?) AS esiste";
//        try (PreparedStatement query = connection.prepareStatement(sql)) {
//            query.setLong(1, user_id);
//            try (ResultSet rs = query.executeQuery()) {
//                return rs.next() && rs.getBoolean("esiste");
//            }
//        }
//    }

    public void ensureUserExists(long userId, String name) throws SQLException {
        String sql = "INSERT OR IGNORE INTO users (user_id, username, battles_enabled) VALUES (?, ?, false)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, name);
            ps.executeUpdate();
        }

        LoggerDb.info(userId, "ensureUserExists");
    }

    public User getUser(long user_id) throws SQLException {
        String sql = "SELECT user_id, username, battles_enabled FROM users WHERE user_id = ?";
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setLong(1, user_id);
            try (ResultSet rs = query.executeQuery()) {
                LoggerDb.info(user_id, "getUser");
                return User.fromSet(rs);
            }
        }
    }

    public void setBattlesEnabled(long user_id, boolean newValue) throws SQLException {
        String sql = "UPDATE users SET battles_enabled = ? WHERE user_id = ?";

        PreparedStatement query = connection.prepareStatement(sql);
        query.setBoolean(1, newValue);
        query.setLong(2, user_id);

        query.execute();

        LoggerDb.info(user_id, "setBattlesEnabled = " + newValue);
    }

    public ArrayList<TeamSlot> addNewPersonalTeam(long user_id) throws SQLException {
        String sql = "INSERT OR IGNORE INTO users_personal_teams (user_id, team_position, pokemon_id, pokemon_name) VALUES (?, ?, -1, 'VUOTO')";
        ArrayList<TeamSlot> team = new ArrayList<>();

        try (PreparedStatement query = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                query.setLong(1, user_id);
                query.setInt(2, i);
                query.addBatch();
                team.add(new TeamSlot(user_id, i, -1, "VUOTO"));
            }
            query.executeBatch();
        }

        LoggerDb.info(user_id, "addNewPersonalTeam");
        return team;
    }

    public ArrayList<TeamSlot> getUserPersonalTeam(long user_id) throws SQLException {
        String sql = "SELECT user_id, team_position, pokemon_id, pokemon_name FROM users_personal_teams WHERE user_id = ? ORDER BY team_position ASC";
        ArrayList<TeamSlot> team = new ArrayList<>();

        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setLong(1, user_id);
            try (ResultSet rs = query.executeQuery()) {
                TeamSlot slot;
                while ((slot = TeamSlot.fromSet(rs)) != null) {
                    team.add(slot);
                }
            }
        }
        LoggerDb.info(user_id, "getUserPersonalTeam");
        return team;
    }

    public void updateTeamSlot(long user_id, int teamPosition, int pokemonId, String pokemonName) throws SQLException {
        String sql = "UPDATE users_personal_teams SET pokemon_id = ?, pokemon_name = ? WHERE user_id = ? AND team_position = ?";

        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setInt(1, pokemonId);
            query.setString(2, pokemonName);
            query.setLong(3, user_id);
            query.setInt(4, teamPosition);
            query.executeUpdate();

        }
        LoggerDb.info(user_id, "updateTeamSlot = (slot:" + teamPosition + ", pokemonId:" + pokemonId + ")");
    }

}
