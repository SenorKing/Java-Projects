# WordGame Multiplayer REST API

`WordGameApi` is a dependency-free Java HTTP server for shared multiplayer WordGame sessions. It reads the same input format as the desktop game: the first line contains the puzzle letters and each following line is an allowed word.

## Start

Compile from the repository root, then run with the input file path:

```sh
javac -d out WordGameApi.java
java -cp out project2.WordGameApi 8080 src/input.txt
```

The port defaults to `8080`. The input path defaults to `src/input.txt`.

## Endpoints

- `POST /api/games` — create a game and register its first player. Body: `{"player":"Alice"}`. Returns `201` with `gameId`, puzzle letters, players, scores, and guess count.
- `GET /api/games/{gameId}` — retrieve game state and current player scores.
- `POST /api/games/{gameId}/guesses` — submit a guess. Body: `{"player":"Alice","guess":"example"}`. Valid guesses score 1 point, or 3 when they contain every puzzle letter. Invalid guesses return `422` with an error.
- `GET /api/games/{gameId}/guesses` — retrieve the shared guess history.

A player is registered automatically on their first guess. A word can only be scored once per game. Game state is held in memory and is lost when the server stops. The API supports browser CORS requests.
