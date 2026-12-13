package com.playverse.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Serves the REST API and the existing frontend from the same origin (so no CORS is needed). */
public class ApiServer {
    private static final int MAX_BODY = 4096;
    /** Only these files are public; nothing else in the project folder can be downloaded. */
    private static final Map<String, String> FILES = Map.of(
            "index.html", "text/html; charset=utf-8",
            "style.css", "text/css; charset=utf-8",
            "app.js", "text/javascript; charset=utf-8");

    private final HttpServer server;
    private final ExecutorService pool = Executors.newFixedThreadPool(8);
    private final Path frontend;
    private final Map<String, Controller> controllers;

    public ApiServer(int port, Path frontend, Map<String, Controller> controllers) throws IOException {
        this.frontend = frontend;
        this.controllers = controllers;
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext("/", this::handle);
        server.setExecutor(pool);
    }

    public void start() { server.start(); }
    public void stop() { server.stop(0); pool.shutdown(); }
    public int port() { return server.getAddress().getPort(); }

    private void handle(HttpExchange x) throws IOException {
        try (x) {
            String path = x.getRequestURI().getPath();
            try {
                if (path.startsWith("/api/")) api(x, path.substring(5));
                else staticFile(x, path);
            } catch (ApiException e) {
                json(x, e.status(), Map.of("error", e.getMessage()));
            } catch (Exception e) {
                e.printStackTrace();
                json(x, 500, Map.of("error", "Internal server error."));
            }
        }
    }

    private void api(HttpExchange x, String path) throws Exception {
        String method = x.getRequestMethod();
        if (path.equals("health")) {
            require(method, "GET");
            json(x, 200, Map.of("status", "UP"));
            return;
        }
        String[] p = path.split("/", -1);
        Controller c = p.length >= 2 && p.length <= 4 && p[1].equals("games") ? controllers.get(p[0]) : null;
        if (c == null) throw ApiException.notFound("Unknown API endpoint.");

        if (p.length == 2) {
            require(method, "POST");
            json(x, 201, c.create(body(x)));
        } else if (p.length == 3) {
            require(method, "GET");
            json(x, 200, c.find(p[2]));
        } else {
            if (!p[3].equals(c.actionName())) throw ApiException.notFound("Unknown API endpoint.");
            require(method, "POST");
            json(x, 200, c.act(p[2], body(x)));
        }
    }

    private static void require(String actual, String expected) {
        if (!actual.equals(expected)) throw new ApiException(405, "Use " + expected + " for this endpoint.");
    }

    private static Map<String, Object> body(HttpExchange x) throws IOException {
        // Requiring JSON stops other websites from posting to this local server with a plain form.
        String type = x.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.toLowerCase().startsWith("application/json")) {
            throw new ApiException(415, "Content-Type must be application/json.");
        }
        byte[] bytes = x.getRequestBody().readNBytes(MAX_BODY + 1);
        if (bytes.length > MAX_BODY) throw new ApiException(413, "Request body is too large.");
        return Json.parseObject(new String(bytes, StandardCharsets.UTF_8));
    }

    private void staticFile(HttpExchange x, String path) throws IOException {
        require(x.getRequestMethod(), "GET");
        String name = path.equals("/") ? "index.html" : path.substring(1);
        String type = FILES.get(name);
        if (type == null) throw ApiException.notFound("File not found.");
        send(x, 200, type, Files.readAllBytes(frontend.resolve(name)));
    }

    private static void json(HttpExchange x, int status, Object value) throws IOException {
        send(x, status, "application/json; charset=utf-8", Json.write(value).getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange x, int status, String type, byte[] bytes) throws IOException {
        x.getResponseHeaders().set("Content-Type", type);
        x.getResponseHeaders().set("Cache-Control", "no-store");
        x.sendResponseHeaders(status, bytes.length);
        x.getResponseBody().write(bytes);
    }
}
