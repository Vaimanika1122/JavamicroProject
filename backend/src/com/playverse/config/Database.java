package com.playverse.config;

import java.sql.*;

/** Embedded H2 database. */
public class Database {
    private final String url;

    public Database(String url) { this.url = url; }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    public void createTables() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS rps_games (id VARCHAR(36) PRIMARY KEY,"
                    + " player_score INT NOT NULL, computer_score INT NOT NULL, rounds_played INT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS hanoi_games (id VARCHAR(36) PRIMARY KEY,"
                    + " disks INT NOT NULL, towers VARCHAR(40) NOT NULL, moves INT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS hangman_games (id VARCHAR(36) PRIMARY KEY,"
                    + " word VARCHAR(30) NOT NULL, guessed VARCHAR(26) NOT NULL)");
        }
    }
}
