package com.playverse.controller;

import com.playverse.model.RpsGame;
import com.playverse.service.RpsService;
import com.playverse.web.Controller;

import java.util.*;

public class RpsController implements Controller {
    private final RpsService service;

    public RpsController(RpsService service) { this.service = service; }

    public Map<String, Object> create(Map<String, Object> body) throws Exception {
        return view(service.create());
    }

    public Map<String, Object> find(String id) throws Exception { return view(service.get(id)); }

    public String actionName() { return "rounds"; }

    public Map<String, Object> act(String id, Map<String, Object> body) throws Exception {
        RpsService.Round r = service.play(id, body.get("choice") instanceof String s ? s : null);
        Map<String, Object> out = view(r.game());
        out.put("playerChoice", r.player().name().toLowerCase(Locale.ROOT));
        out.put("computerChoice", r.computer().name().toLowerCase(Locale.ROOT));
        out.put("result", r.result());
        out.put("message", switch (r.result()) {
            case "WIN" -> "You win this round! ✨";
            case "LOSE" -> "Computer wins this round.";
            default -> "It’s a tie. Play again!";
        });
        return out;
    }

    private static Map<String, Object> view(RpsGame g) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", g.id());
        m.put("playerScore", g.playerScore());
        m.put("computerScore", g.computerScore());
        m.put("roundsPlayed", g.roundsPlayed());
        m.put("round", g.roundsPlayed() + 1); // the number the UI shows
        return m;
    }
}
