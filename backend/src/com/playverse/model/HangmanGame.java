package com.playverse.model;

/** guessed holds the letters tried so far, in order. Mistakes and status are derived from it. */
public record HangmanGame(String id, String word, String guessed) {
    public static final int MAX_MISTAKES = 6;

    public int mistakes() {
        return (int) guessed.chars().filter(c -> word.indexOf(c) < 0).count();
    }

    public boolean won() { return word.chars().allMatch(c -> guessed.indexOf(c) >= 0); }
    public boolean lost() { return mistakes() >= MAX_MISTAKES; }
    public boolean over() { return won() || lost(); }
}
