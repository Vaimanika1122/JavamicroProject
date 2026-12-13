package com.playverse.service;

import com.playverse.model.HangmanGame;
import com.playverse.model.Word;
import com.playverse.repository.HangmanRepository;
import com.playverse.repository.WordRepository;
import com.playverse.web.ApiException;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class HangmanService {
    private final HangmanRepository games;
    private final WordRepository words;
    private final SecureRandom random = new SecureRandom();

    public HangmanService(HangmanRepository games, WordRepository words) {
        this.games = games;
        this.words = words;
    }

    /** Starts a game; never repeats the word of the previous game, if one is given. */
    public HangmanGame create(String previousId) throws SQLException {
        String previous = previousId == null ? null
                : games.findById(previousId).map(HangmanGame::word).orElse(null);
        List<Word> choices = words.findAll().stream().filter(w -> !w.word().equals(previous)).toList();
        String word = choices.get(random.nextInt(choices.size())).word();
        HangmanGame game = new HangmanGame(UUID.randomUUID().toString(), word, "");
        games.save(game);
        return game;
    }

    public HangmanGame get(String id) throws SQLException {
        return games.findById(id).orElseThrow(() -> ApiException.notFound("Game not found."));
    }

    public Word details(HangmanGame game) { return words.find(game.word()); }

    public synchronized HangmanGame guess(String id, String letter) throws SQLException {
        HangmanGame game = get(id);
        if (letter == null || !letter.matches("[A-Za-z]")) {
            throw ApiException.badRequest("letter must be a single letter A-Z.");
        }
        String l = letter.toUpperCase(java.util.Locale.ROOT);
        if (game.over()) throw ApiException.conflict("This game is over. Start a new word.");
        if (game.guessed().contains(l)) throw ApiException.conflict("You already guessed " + l + ".");
        HangmanGame next = new HangmanGame(id, game.word(), game.guessed() + l);
        games.save(next);
        return next;
    }
}
