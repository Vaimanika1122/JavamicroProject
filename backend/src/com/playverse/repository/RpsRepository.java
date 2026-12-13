package com.playverse.repository;

import com.playverse.config.Database;
import com.playverse.model.RpsGame;

import java.sql.*;
import java.util.Optional;

public class RpsRepository {
    private final Database db;

    public RpsRepository(Database db) { this.db = db; }

    public void save(RpsGame g) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement s = c.prepareStatement("MERGE INTO rps_games KEY(id) VALUES (?,?,?,?)")) {
            s.setString(1, g.id());
            s.setInt(2, g.playerScore());
            s.setInt(3, g.computerScore());
            s.setInt(4, g.roundsPlayed());
            s.executeUpdate();
        }
    }

    public Optional<RpsGame> findById(String id) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement s = c.prepareStatement("SELECT * FROM rps_games WHERE id = ?")) {
            s.setString(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(new RpsGame(id, r.getInt("player_score"),
                        r.getInt("computer_score"), r.getInt("rounds_played"))) : Optional.empty();
            }
        }
    }
}
