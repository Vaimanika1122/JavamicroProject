package com.playverse.repository;

import com.playverse.config.Database;
import com.playverse.model.HanoiGame;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class HanoiRepository {
    private final Database db;

    public HanoiRepository(Database db) { this.db = db; }

    public void save(HanoiGame g) throws SQLException {
        // Stored as e.g. "4,3|2|1" (towers separated by |).
        String towers = g.towers().stream()
                .map(t -> t.stream().map(String::valueOf).collect(Collectors.joining(",")))
                .collect(Collectors.joining("|"));
        try (Connection c = db.connect();
             PreparedStatement s = c.prepareStatement("MERGE INTO hanoi_games KEY(id) VALUES (?,?,?,?)")) {
            s.setString(1, g.id());
            s.setInt(2, g.disks());
            s.setString(3, towers);
            s.setInt(4, g.moves());
            s.executeUpdate();
        }
    }

    public Optional<HanoiGame> findById(String id) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement s = c.prepareStatement("SELECT * FROM hanoi_games WHERE id = ?")) {
            s.setString(1, id);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) return Optional.empty();
                List<List<Integer>> towers = new ArrayList<>();
                for (String part : r.getString("towers").split("\\|", -1)) {
                    towers.add(Arrays.stream(part.split(",")).filter(v -> !v.isEmpty())
                            .map(Integer::valueOf).collect(Collectors.toCollection(ArrayList::new)));
                }
                return Optional.of(new HanoiGame(id, r.getInt("disks"), towers, r.getInt("moves")));
            }
        }
    }
}
