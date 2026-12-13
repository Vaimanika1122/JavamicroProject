package com.playverse.controller;

import com.playverse.model.HanoiGame;
import com.playverse.service.HanoiService;
import com.playverse.web.ApiException;
import com.playverse.web.Controller;

import java.util.*;

public class HanoiController implements Controller {
    private final HanoiService service;

    public HanoiController(HanoiService service) { this.service = service; }

    public Map<String, Object> create(Map<String, Object> body) throws Exception {
        return view(service.create(integer(body, "disks")));
    }

    public Map<String, Object> find(String id) throws Exception { return view(service.get(id)); }

    public String actionName() { return "moves"; }

    public Map<String, Object> act(String id, Map<String, Object> body) throws Exception {
        return view(service.move(id, integer(body, "from"), integer(body, "to")));
    }

    private static int integer(Map<String, Object> body, String key) {
        if (body.get(key) instanceof Integer i) return i;
        throw ApiException.badRequest(key + " must be a whole number.");
    }

    private static Map<String, Object> view(HanoiGame g) {
        String message = g.won()
                ? "Puzzle solved in " + g.moves() + " moves! "
                  + (g.moves() == g.minimumMoves() ? "Perfect — minimum moves!" : "Can you do it in fewer moves?")
                : g.moves() == 0 ? "Move all disks from tower A to tower C." : "Nice move. Keep going!";
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", g.id());
        m.put("disks", g.disks());
        m.put("towers", g.towers());
        m.put("moves", g.moves());
        m.put("minimumMoves", g.minimumMoves());
        m.put("won", g.won());
        m.put("message", message);
        return m;
    }
}
