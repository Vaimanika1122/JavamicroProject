# PlayVerse Java backend

Java backend for the existing frontend (`index.html`, `style.css`, `app.js`). It serves the page and the REST API together.

## Requirements
JDK 17 or newer. Nothing else: the HTTP server is part of the JDK and the H2 database jar is in `lib/`.

## Run
- Windows: double-click `backend\run.bat`
- macOS / Linux: `sh backend/run.sh` (other port: `sh backend/run.sh 9000`)

Then open http://localhost:8080. Do not open `index.html` directly or through Live Server: the games need the Java server.
Stop with Ctrl+C.

## Test
`backend\test.bat` or `sh backend/test.sh`. The tests use an in-memory database.

## Structure
    backend/src/com/playverse/
      App.java       startup and wiring
      config/        database connection and tables
      web/           HTTP server, routing, JSON, errors
      controller/    request and response handling
      service/       game rules and validation
      repository/    SQL and the Hangman word bank
      model/         game data

## API
Request bodies are JSON and every POST needs `Content-Type: application/json`.
Errors look like `{"error":"message"}`.

| Method and path | Body | Returns |
|---|---|---|
| GET /api/health | | status |
| POST /api/rps/games | {} | new game (201) |
| GET /api/rps/games/{id} | | id, playerScore, computerScore, roundsPlayed, round |
| POST /api/rps/games/{id}/rounds | {"choice":"rock"} | game plus playerChoice, computerChoice, result (WIN, LOSE, TIE), message |
| POST /api/hanoi/games | {"disks":4} (3 to 5) | new game (201) |
| GET /api/hanoi/games/{id} | | id, disks, towers (bottom to top), moves, minimumMoves, won, message |
| POST /api/hanoi/games/{id}/moves | {"from":0,"to":2} | updated game |
| POST /api/hangman/games | {} or {"previousGameId":"..."} | new game (201); previous word is not repeated |
| GET /api/hangman/games/{id} | | id, category, hint, slots, correctLetters, wrongLetters, mistakes, maxMistakes, remainingAttempts, status (PLAYING, WON, LOST), message; word only when over |
| POST /api/hangman/games/{id}/guesses | {"letter":"A"} | updated game |

Status codes: 400 invalid input, 404 unknown game or path, 405 wrong method, 409 move not allowed, 413 body too large, 415 not JSON, 500 server error.

## Data
Games are stored in `backend/data/` (created on first run). Delete that folder to clear them.
As before, reloading the page starts fresh games.

H2 (lib/h2.jar) is a third-party library, dual licensed MPL 2.0 / EPL 1.0.
