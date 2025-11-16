package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

public class Database {

    private final Connection connection;

    public Database(String url, String user, String password) {
        try {
            this.connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось подключиться к БД: " + url, e);
        }
    }

    public void execute(String query, Map<String, String> row) {
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            int index = 1;
            for (String column : row.keySet()) {
                ps.setString(index++, row.get(column));
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка execute: " + query, e);
        }
    }

    public void execute(String query) {
        try (Statement statement = connection.createStatement()) {
            statement.execute(query);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка execute: " + query, e);
        }

    }

}
