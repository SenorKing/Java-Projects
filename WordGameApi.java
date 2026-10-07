package project2;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small dependency-free REST API for multiplayer WordGame sessions.
 *
 * Endpoints:
 *   POST /api/games                 {"player":"Alice"}
 *   GET  /api/games/{gameId}
 *   POST /api/games/{gameId}/guesses {"player":"Alice","guess":"word"}
 *   GET  /api/games/{gameId}/guesses
 *
 * Start with: java project2.WordGameApi [port] [input-file]
 */
public final class WordGameApi {
    private static final Map<String, Game> GAMES = new ConcurrentHashMap<>();
    private static final Pattern STRING_FIELD = Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"\\\\])*)\\\"");
    private static final Pattern GAME_PATH = Pattern.compile("^/api/games/([^/]+)(?:/(guesses))?/?$");

    private WordGameApi() { }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        Path input = args.length > 1 ? Path.of(args[1]) : Path.of("src/input.txt");
        WordData data = loadWords(input);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/games", exchange -> handle(exchange, data));
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("WordGame API listening on http://localhost:" + port);
    }

    private static WordData loadWords(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty() || lines.get(0).trim().isEmpty()) {
            throw new IOException("Word list must start with the puzzle letters: " + path);
        }
        String letters = lines.get(0).trim();
        List<String> validWords = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String word = lines.get(i).trim();
            if (!word.isEmpty()) validWords.add(word.toLowerCase());
        }
        return new WordData(letters, validWords);
    }

    private static void handle(HttpExchange exchange, WordData data) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if ("/api/games".equals(path) || "/api/games/".equals(path)) {
                if (!"POST".equals(method)) {
                    send(exchange, 405, error("Use POST to create a game"));
                    return;
                }
                Map<String, String> body = readJson(exchange.getRequestBody());
                String player = body.get("player");
                if (player == null || player.trim().isEmpty()) {
                    send(exchange, 400, error("player is required"));
                    return;
                }
                Game game = new Game(data);
                game.addPlayer(player.trim());
                GAMES.put(game.id, game);
                send(exchange, 201, game.toJson());
                return;
            }

            Matcher matcher = GAME_PATH.matcher(path);
            if (!matcher.matches()) {
                send(exchange, 404, error("Route not found"));
                return;
            }
            Game game = GAMES.get(matcher.group(1));
            if (game == null) {
                send(exchange, 404, error("Game not found"));
                return;
            }
            boolean guessesRoute = matcher.group(2) != null;
            if (guessesRoute && "POST".equals(method)) {
                Map<String, String> body = readJson(exchange.getRequestBody());
                String player = body.get("player");
                String guess = body.get("guess");
                if (player == null || player.trim().isEmpty() || guess == null || guess.trim().isEmpty()) {
                    send(exchange, 400, error("player and guess are required"));
                    return;
                }
                GuessResult result = game.submit(player.trim(), guess.trim());
                send(exchange, result.accepted ? 201 : 422, result.toJson());
            } else if (guessesRoute && "GET".equals(method)) {
                send(exchange, 200, game.guessesJson());
            } else if (!guessesRoute && "GET".equals(method)) {
                send(exchange, 200, game.toJson());
            } else {
                exchange.getResponseHeaders().set("Allow", guessesRoute ? "GET, POST" : "GET");
                send(exchange, 405, error("Method not allowed"));
            }
        } catch (IllegalArgumentException e) {
            send(exchange, 400, error(e.getMessage()));
        } catch (Exception e) {
            send(exchange, 500, error("Internal server error"));
        }
    }

    private static Map<String, String> readJson(InputStream input) throws IOException {
        String body = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> fields = new LinkedHashMap<>();
        Matcher matcher = STRING_FIELD.matcher(body);
        while (matcher.find()) fields.put(matcher.group(1), unescape(matcher.group(2)));
        if (!body.trim().isEmpty() && fields.isEmpty()) throw new IllegalArgumentException("Expected a JSON object with string fields");
        return fields;
    }

    private static String unescape(String value) {
        return value.replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r");
    }

    private static String error(String message) {
        return "{\"error\":" + quote(message) + "}";
    }

    private static String quote(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"': result.append("\\\""); break;
                case '\\': result.append("\\\\"); break;
                case '\n': result.append("\\n"); break;
                case '\r': result.append("\\r"); break;
                case '\t': result.append("\\t"); break;
                default:
                    if (c < 0x20) result.append(String.format("\\u%04x", (int) c));
                    else result.append(c);
            }
        }
        return result.append('"').toString();
    }

    private static void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) { output.write(bytes); }
    }

    private static final class WordData {
        final String letters;
        final List<String> validWords;
        WordData(String letters, List<String> validWords) {
            this.letters = letters;
            this.validWords = Collections.unmodifiableList(new ArrayList<>(validWords));
        }
    }

    private static final class Game {
        final String id = UUID.randomUUID().toString();
        final WordData data;
        final Map<String, Integer> scores = new LinkedHashMap<>();
        final List<Map<String, Object>> guesses = new ArrayList<>();

        Game(WordData data) { this.data = data; }

        synchronized void addPlayer(String player) { scores.putIfAbsent(player, 0); }

        synchronized GuessResult submit(String player, String rawGuess) {
            addPlayer(player);
            String guess = rawGuess.toLowerCase();
            if (guess.length() < 5) return GuessResult.invalid("Guess must be at least 5 letters long");
            if (!guess.startsWith(data.letters.substring(0, 1).toLowerCase())) return GuessResult.invalid("Guess must start with the first puzzle letter");
            for (char c : guess.toCharArray()) {
                if (data.letters.toLowerCase().indexOf(c) < 0) return GuessResult.invalid("Guess contains a letter outside the puzzle letters");
            }
            if (!data.validWords.contains(guess)) return GuessResult.invalid("Guess is not in the valid word list");
            for (Map<String, Object> previous : guesses) {
                if (guess.equals(previous.get("word"))) return GuessResult.invalid("Word has already been guessed in this game");
            }
            boolean usesAllLetters = true;
            for (char c : data.letters.toLowerCase().toCharArray()) {
                if (guess.indexOf(c) < 0) { usesAllLetters = false; break; }
            }
            int points = usesAllLetters ? 3 : 1;
            scores.put(player, scores.get(player) + points);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("player", player);
            entry.put("word", guess);
            entry.put("points", points);
            guesses.add(entry);
            return GuessResult.valid(player, guess, points, scores.get(player));
        }

        synchronized String toJson() {
            StringBuilder scoreJson = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Integer> score : scores.entrySet()) {
                if (!first) scoreJson.append(',');
                first = false;
                scoreJson.append(quote(score.getKey())).append(':').append(score.getValue());
            }
            scoreJson.append('}');
            return "{\"gameId\":" + quote(id) + ",\"letters\":" + quote(data.letters)
                    + ",\"players\":" + stringArray(new ArrayList<>(scores.keySet()))
                    + ",\"scores\":" + scoreJson + ",\"guessCount\":" + guesses.size() + "}";
        }

        synchronized String guessesJson() {
            StringBuilder json = new StringBuilder("{\"gameId\":").append(quote(id)).append(",\"guesses\":[");
            for (int i = 0; i < guesses.size(); i++) {
                if (i > 0) json.append(',');
                Map<String, Object> guess = guesses.get(i);
                json.append("{\"player\":").append(quote((String) guess.get("player")))
                        .append(",\"word\":").append(quote((String) guess.get("word")))
                        .append(",\"points\":").append(guess.get("points")).append('}');
            }
            return json.append("]}").toString();
        }
    }

    private static String stringArray(List<String> values) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) json.append(',');
            json.append(quote(values.get(i)));
        }
        return json.append(']').toString();
    }

    private static final class GuessResult {
        final boolean accepted;
        final String message;
        final String player;
        final String word;
        final int points;
        final int score;

        private GuessResult(boolean accepted, String message, String player, String word, int points, int score) {
            this.accepted = accepted; this.message = message; this.player = player; this.word = word; this.points = points; this.score = score;
        }
        static GuessResult invalid(String message) { return new GuessResult(false, message, null, null, 0, 0); }
        static GuessResult valid(String player, String word, int points, int score) { return new GuessResult(true, "accepted", player, word, points, score); }
        String toJson() {
            if (!accepted) return "{\"accepted\":false,\"error\":" + quote(message) + "}";
            return "{\"accepted\":true,\"player\":" + quote(player) + ",\"word\":" + quote(word)
                    + ",\"points\":" + points + ",\"score\":" + score + "}";
        }
    }
}
