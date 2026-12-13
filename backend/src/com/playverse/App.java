package com.playverse;

import com.playverse.config.Database;
import com.playverse.controller.*;
import com.playverse.repository.*;
import com.playverse.service.*;
import com.playverse.web.ApiServer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Entry point. Usage: App [frontendDir] [port] */
public class App {
    public static ApiServer start(Path frontend, int port, String jdbcUrl) throws Exception {
        Database db = new Database(jdbcUrl);
        db.createTables();
        ApiServer server = new ApiServer(port, frontend, Map.of(
                "rps", new RpsController(new RpsService(new RpsRepository(db))),
                "hanoi", new HanoiController(new HanoiService(new HanoiRepository(db))),
                "hangman", new HangmanController(new HangmanService(new HangmanRepository(db), new WordRepository()))));
        server.start();
        return server;
    }

    public static void main(String[] args) throws Exception {
        Path frontend = Path.of(args.length > 0 ? args[0] : "..").toAbsolutePath().normalize();
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        if (!Files.exists(frontend.resolve("index.html"))) {
            System.err.println("index.html not found in " + frontend);
            System.exit(1);
        }
        Path data = Path.of("data").toAbsolutePath();
        start(frontend, port, "jdbc:h2:file:" + data.resolve("playverse") + ";DB_CLOSE_DELAY=-1"); // keep the database open between requests
        System.out.println("PlayVerse is running at http://localhost:" + port);
    }
}
