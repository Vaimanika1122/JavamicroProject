package com.playverse.controller;

import com.playverse.model.HangmanGame;
import com.playverse.model.Word;
import com.playverse.service.HangmanService;
import com.playverse.web.Controller;

import java.util.*;

public class HangmanController implements Controller {
    private final HangmanService service;

    public HangmanController(HangmanService service) { this.service = service; }

    public Map<String, Object> create(Map<String, Object> body) throws Exception {
        return view(service.create(body.get("previousGameId") instanceof String s ? s : null));
    }

    public Map<String, Object> find(String id) throws Exception { return view(service.get(id)); }

    public String actionName() { return "guesses"; }

    public Map<String, Object> act(String id, Map<String, Object> body) throws Exception {
        return view(service.guess(id, body.get("letter") instanceof String s ? s : null));
    }

    /** The secret word is only included once the game is over. */
    private Map<String, Object> view(HangmanGame g) {
        Word w = service.details(g);
        List<String> slots = g.word().chars().mapToObj(c -> (char) c)
                .map(c -> g.over() || g.guessed().indexOf(c) >= 0 ? String.valueOf(c) : "").toList();
        List<String> correct = new ArrayList<>(), wrong = new ArrayList<>();
        for (char c : g.guessed().toCharArray()) {
            (g.word().indexOf(c) >= 0 ? correct : wrong).add(String.valueOf(c));
        }

        String message;
        if (g.won()) message = "You got it! Brilliant guessing. ✨";
        else if (g.lost()) message = "Game over! The word was " + g.word() + ".";
        else if (g.guessed().isEmpty()) message = "Guess a letter to reveal the word.";
        else message = g.word().indexOf(g.guessed().charAt(g.guessed().length() - 1)) >= 0
                ? "Good guess! Keep going." : "Not quite. Try another letter.";

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", g.id());
        m.put("category", w.category());
        m.put("hint", w.hint());
        m.put("slots", slots);
        m.put("correctLetters", correct);
        m.put("wrongLetters", wrong);
        m.put("mistakes", g.mistakes());
        m.put("maxMistakes", HangmanGame.MAX_MISTAKES);
        m.put("remainingAttempts", HangmanGame.MAX_MISTAKES - g.mistakes());
        m.put("status", g.won() ? "WON" : g.lost() ? "LOST" : "PLAYING");
        m.put("message", message);
        if (g.over()) m.put("word", g.word());
        return m;
    }
}
