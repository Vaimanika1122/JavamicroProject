package com.playverse;

import com.playverse.repository.WordRepository;
import com.playverse.web.ApiServer;

import java.net.URI;
import java.net.http.*;
import java.nio.file.Path;
import java.util.regex.*;
import java.util.stream.Collectors;

/** End-to-end tests over real HTTP against an in-memory database. No test library needed. */
public class ApiTest {
    static final HttpClient HTTP = HttpClient.newHttpClient();
    static String base;
    static int passed, failed;

    record Res(int status, String body) {
        String id() { return field("id"); }
        String field(String name) {
            Matcher m = Pattern.compile("\"" + name + "\":\"?([^\",}\\]]*)").matcher(body);
            return m.find() ? m.group(1) : null;
        }
        boolean has(String s) { return body.contains(s); }
    }

    static Res send(String method, String path, String body) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (body != null) b.header("Content-Type", "application/json");
        HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
        return new Res(r.statusCode(), r.body());
    }

    static Res post(String path, String body) throws Exception { return send("POST", path, body); }
    static Res get(String path) throws Exception { return send("GET", path, null); }

    static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    public static void main(String[] args) throws Exception {
        Path frontend = Path.of(args.length > 0 ? args[0] : "..").toAbsolutePath().normalize();
        ApiServer server = App.start(frontend, 0, "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        base = "http://localhost:" + server.port();
        try {
            rps();
            hanoi();
            hangman();
            general();
        } finally {
            server.stop();
        }
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    static void rps() throws Exception {
        Res g = post("/api/rps/games", "{}");
        check("rps: new game starts at 0-0, round 1", g.status == 201 && g.has("\"playerScore\":0")
                && g.has("\"computerScore\":0") && g.has("\"round\":1"));
        int wins = 0, losses = 0;
        boolean consistent = true;
        String[] moves = {"rock", "paper", "scissors"};
        for (int i = 0; i < 60; i++) {
            Res r = post("/api/rps/games/" + g.id() + "/rounds", "{\"choice\":\"" + moves[i % 3] + "\"}");
            int p = i % 3, c = java.util.List.of(moves).indexOf(r.field("computerChoice"));
            String expected = p == c ? "TIE" : (p - c + 3) % 3 == 1 ? "WIN" : "LOSE";
            consistent &= r.status == 200 && expected.equals(r.field("result"));
            if (expected.equals("WIN")) wins++;
            if (expected.equals("LOSE")) losses++;
        }
        Res end = get("/api/rps/games/" + g.id());
        check("rps: winner is correct over 60 rounds", consistent);
        check("rps: scores and rounds persist", end.has("\"playerScore\":" + wins + ",")
                && end.has("\"computerScore\":" + losses + ",") && end.has("\"round\":61"));
        check("rps: invalid choice is 400",
                post("/api/rps/games/" + g.id() + "/rounds", "{\"choice\":\"lizard\"}").status == 400);
    }

    static void hanoi() throws Exception {
        for (int disks = 3; disks <= 5; disks++) {
            Res g = post("/api/hanoi/games", "{\"disks\":" + disks + "}");
            Res last = solve(g.id(), disks, 0, 2, 1);
            int best = (1 << disks) - 1;
            check("hanoi: " + disks + " disks solved in " + best, last.has("\"won\":true")
                    && last.has("\"moves\":" + best + ",") && last.has("Perfect"));
            check("hanoi: no moves after solving (" + disks + ")", move(g.id(), 2, 0).status == 409);
        }
        String id = post("/api/hanoi/games", "{\"disks\":3}").id();
        check("hanoi: empty tower rejected", move(id, 1, 0).status == 409);
        move(id, 0, 1);
        Res illegal = move(id, 0, 1);
        check("hanoi: larger on smaller rejected", illegal.status == 409 && illegal.has("Not allowed"));
        check("hanoi: rejected move changes nothing",
                get("/api/hanoi/games/" + id).has("\"towers\":[[3,2],[1],[]],\"moves\":1"));
        check("hanoi: bad tower number is 400", move(id, 0, 7).status == 400);
        check("hanoi: same tower is 400", move(id, 0, 0).status == 400);
        check("hanoi: bad disk count is 400", post("/api/hanoi/games", "{\"disks\":9}").status == 400);
    }

    static Res move(String id, int from, int to) throws Exception {
        return post("/api/hanoi/games/" + id + "/moves", "{\"from\":" + from + ",\"to\":" + to + "}");
    }

    static Res solve(String id, int n, int from, int to, int spare) throws Exception {
        if (n == 1) return move(id, from, to);
        solve(id, n - 1, from, spare, to);
        move(id, from, to);
        return solve(id, n - 1, spare, to, from);
    }

    static Res guess(String id, char c) throws Exception {
        return post("/api/hangman/games/" + id + "/guesses", "{\"letter\":\"" + c + "\"}");
    }

    static void hangman() throws Exception {
        Res g = post("/api/hangman/games", "{}");
        check("hangman: category and hint, word hidden", g.status == 201 && g.field("category") != null
                && g.field("hint") != null && !g.has("\"word\""));
        check("hangman: invalid letter is 400", guess(g.id(), '7').status == 400);
        guess(g.id(), 'e');
        check("hangman: repeated letter is 409", guess(g.id(), 'E').status == 409);

        // No word in the bank contains J, Q, V, X, Z or F, so six of these always lose.
        String lose = post("/api/hangman/games", "{}").id();
        Res r = null;
        boolean hidden = true;
        for (char c : "JQVXZF".toCharArray()) {
            if (r != null) hidden &= !r.has("\"word\"");
            r = guess(lose, c);
        }
        check("hangman: hidden until the end", hidden);
        check("hangman: 6 mistakes loses and reveals", r.has("\"status\":\"LOST\"")
                && r.field("word") != null && r.has("\"remainingAttempts\":0"));
        check("hangman: no guesses after loss", guess(lose, 'A').status == 409);

        // Win a game: the test looks the answer up by its hint.
        Res n = post("/api/hangman/games", "{}");
        String answer = new WordRepository().findAll().stream()
                .filter(w -> n.has("\"hint\":\"" + w.hint() + "\"")).findFirst().orElseThrow().word();
        for (char c : answer.chars().distinct().mapToObj(i -> String.valueOf((char) i))
                .collect(Collectors.joining()).toCharArray()) {
            r = guess(n.id(), c);
        }
        check("hangman: all letters wins", r.has("\"status\":\"WON\"") && answer.equals(r.field("word")));

        boolean noRepeat = true;
        String previousId = n.id(), previousWord = answer;
        for (int i = 0; i < 40; i++) {
            Res next = post("/api/hangman/games", "{\"previousGameId\":\"" + previousId + "\"}");
            for (char c : "JQVXZF".toCharArray()) r = guess(next.id(), c);
            noRepeat &= !previousWord.equals(r.field("word"));
            previousId = next.id();
            previousWord = r.field("word");
        }
        check("hangman: word not repeated back to back", noRepeat);
    }

    static void general() throws Exception {
        check("frontend: index.html served", get("/").has("rps-panel"));
        check("frontend: app.js served", get("/app.js").has("/hanoi/games"));
        check("security: other files not served", get("/README.txt").status == 404
                && get("/backend/lib/h2.jar").status == 404);
        check("errors: unknown game is 404", get("/api/rps/games/nope").status == 404);
        check("errors: unknown endpoint is 404", get("/api/chess/games/1").status == 404);
        check("errors: wrong method is 405", get("/api/rps/games").status == 405);
        check("errors: malformed JSON is 400", post("/api/hanoi/games", "{disks:3").status == 400);
        check("errors: oversized body is 413",
                post("/api/rps/games", "{\"x\":\"" + "a".repeat(5000) + "\"}").status == 413);
        check("health", get("/api/health").has("UP"));
    }
}
