package com.playverse.service;

import com.playverse.model.Move;
import com.playverse.model.RpsGame;
import com.playverse.repository.RpsRepository;
import com.playverse.web.ApiException;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

public class RpsService {
    public record Round(RpsGame game, Move player, Move computer, String result) { }

    private final RpsRepository repository;
    private final SecureRandom random = new SecureRandom();

    public RpsService(RpsRepository repository) { this.repository = repository; }

    public RpsGame create() throws SQLException {
        RpsGame game = new RpsGame(UUID.randomUUID().toString(), 0, 0, 0);
        repository.save(game);
        return game;
    }

    public RpsGame get(String id) throws SQLException {
        return repository.findById(id).orElseThrow(() -> ApiException.notFound("Game not found."));
    }

    // synchronized: two simultaneous requests must not overwrite each other's update
    public synchronized Round play(String id, String choice) throws SQLException {
        RpsGame game = get(id);
        Move player = parse(choice);
        Move computer = Move.values()[random.nextInt(3)];
        String result = player == computer ? "TIE" : player.beats(computer) ? "WIN" : "LOSE";
        RpsGame next = new RpsGame(id,
                game.playerScore() + (result.equals("WIN") ? 1 : 0),
                game.computerScore() + (result.equals("LOSE") ? 1 : 0),
                game.roundsPlayed() + 1);
        repository.save(next);
        return new Round(next, player, computer, result);
    }

    private static Move parse(String choice) {
        for (Move m : Move.values()) {
            if (m.name().toLowerCase(Locale.ROOT).equals(choice)) return m;
        }
        throw ApiException.badRequest("choice must be rock, paper or scissors.");
    }
}
