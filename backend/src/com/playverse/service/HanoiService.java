package com.playverse.service;

import com.playverse.model.HanoiGame;
import com.playverse.repository.HanoiRepository;
import com.playverse.web.ApiException;

import java.sql.SQLException;
import java.util.*;

public class HanoiService {
    private final HanoiRepository repository;

    public HanoiService(HanoiRepository repository) { this.repository = repository; }

    public HanoiGame create(int disks) throws SQLException {
        if (disks < 3 || disks > 5) throw ApiException.badRequest("disks must be 3, 4 or 5.");
        List<Integer> first = new ArrayList<>();
        for (int size = disks; size >= 1; size--) first.add(size);
        HanoiGame game = new HanoiGame(UUID.randomUUID().toString(), disks,
                List.of(first, new ArrayList<>(), new ArrayList<>()), 0);
        repository.save(game);
        return game;
    }

    public HanoiGame get(String id) throws SQLException {
        return repository.findById(id).orElseThrow(() -> ApiException.notFound("Game not found."));
    }

    public synchronized HanoiGame move(String id, int from, int to) throws SQLException {
        HanoiGame game = get(id);
        if (from < 0 || from > 2 || to < 0 || to > 2) throw ApiException.badRequest("Towers are numbered 0 to 2.");
        if (from == to) throw ApiException.badRequest("Choose two different towers.");
        if (game.won()) throw ApiException.conflict("The puzzle is already solved.");

        List<Integer> source = game.towers().get(from);
        List<Integer> target = game.towers().get(to);
        if (source.isEmpty()) throw ApiException.conflict("That tower is empty. Select a tower with a disk.");
        int disk = source.get(source.size() - 1);
        if (!target.isEmpty() && disk > target.get(target.size() - 1)) {
            throw ApiException.conflict("Not allowed: a larger disk cannot sit on a smaller disk.");
        }
        target.add(source.remove(source.size() - 1));
        HanoiGame next = new HanoiGame(id, game.disks(), game.towers(), game.moves() + 1);
        repository.save(next);
        return next;
    }
}
