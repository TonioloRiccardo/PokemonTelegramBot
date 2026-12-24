package org.telegram_bot.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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

    public void addNewUser(User user) throws SQLException {
        String sql = "INSERT INTO users (user_id, username, battles_enabled) VALUES (?, ?, ?)";

        PreparedStatement query = connection.prepareStatement(sql);
        query.setLong(1, user.getUserId());
        query.setString(2, user.getUsername());
        query.setBoolean(3, user.areBattlesEnabled());

        query.execute();
    }

    public boolean existUser(Long user_id) throws SQLException {
    String sql = "SELECT EXISTS(SELECT 1 FROM users WHERE user_id = ?) AS esiste";

        PreparedStatement query = connection.prepareStatement(sql);
        query.setLong(1, user_id);

        query.execute();

        return query.getResultSet().getBoolean("esiste");
    }

    public User getUser(Long user_id) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        PreparedStatement query = connection.prepareStatement(sql);
        query.setLong(1, user_id);

        query.execute();

        return User.fromSet(query.getResultSet());
    }

    public void setBattlesEnabled(long user_id, boolean newValue) throws SQLException {
        String sql = "UPDATE users SET battles_enabled = ? WHERE user_id = ?";

        PreparedStatement query = connection.prepareStatement(sql);
        query.setBoolean(1, newValue);
        query.setLong(2, user_id);

        query.execute();
    }

}
