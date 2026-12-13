package com.playverse.repository;

import com.playverse.model.Word;

import java.util.List;

/** The word bank, moved from app.js so the browser never receives the answers. */
public class WordRepository {
    private static final List<Word> WORDS = List.of(
            new Word("KEYBOARD", "TECHNOLOGY", "You use it to type."),
            new Word("RAINBOW", "NATURE", "It appears in the sky after rain."),
            new Word("LIBRARY", "PLACES", "A quiet place full of books."),
            new Word("PINEAPPLE", "FOOD", "A tropical fruit with a spiky outside."),
            new Word("ELEPHANT", "ANIMALS", "A large animal with a trunk."),
            new Word("SUNSHINE", "NATURE", "Bright light from the sun."),
            new Word("BACKPACK", "EVERYDAY", "You carry your books in it."),
            new Word("MOUNTAIN", "NATURE", "A very high landform."),
            new Word("CHOCOLATE", "FOOD", "A sweet treat made from cocoa."),
            new Word("NOTEBOOK", "EVERYDAY", "You write your notes in it."));

    public List<Word> findAll() { return WORDS; }

    public Word find(String word) {
        return WORDS.stream().filter(w -> w.word().equals(word)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Unknown word in database"));
    }
}
