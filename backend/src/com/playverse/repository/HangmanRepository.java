package com.playverse.repository;

import com.playverse.config.Database;
import com.playverse.model.HangmanGame;

import java.sql.*;
import java.util.Optional;

public class HangmanRepository {
    private final Database db;

    public HangmanRepository(Database db) { this.db = db; }

    public void save(HangmanGame g) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement s = c.prepareStatement("MERGE INTO hangman_games KEY(id) VALUES (?,?,?)")) {
            s.setString(1, g.id());
            s.setString(2, g.word());
            s.setString(3, g.guessed());
            s.executeUpdate();
        }
    }

    public Optional<HangmanGame> findById(String id) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement s = c.prepareStatement("SELECT * FROM hangman_games WHERE id = ?")) {
            s.setString(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(new HangmanGame(id, r.getString("word"), r.getString("guessed")))
                        : Optional.empty();
            }
        }
    }
}
