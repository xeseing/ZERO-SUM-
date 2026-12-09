# ZERO-SUM: CE-III milestone 1 (skeleton)

**ZERO-SUM: A Self-Learning Connect Four Engine Using Reinforcement Learning and Parallel Self-Play**

Course: Programming in Java (25CSE0202), CE-III Java Project Evaluation.

## Problem statement

Game bots usually need hand-written rules or many labelled examples. Connect Four has no labelled "best move" data, so our problem is this: can a program learn to play Connect Four from only the result of each game (win, draw or loss), using only the Java features of this course? The users are a player at a terminal, who plays against a friend or a bot, and the team as developers, who measure whether the bot really learns.

## What milestone 1 shows

The text menu looks like this:

```
=== ZERO-SUM (milestone 1) ===
1 Play vs a friend
2 Play vs RandomBot
3 Play vs LearningBot
4 Let LearningBot practice
5 Game history and stats
6 Check database connection (MySQL planned)
0 Exit
```

- 1: two people play at the same terminal. The game is saved to `data/games.txt`.
- 2: you play against a bot that picks a random free column. The game is saved.
- 3: you play against LearningBot with exploration off. Playing people does not change its notebook. The game is saved.
- 4: LearningBot plays practice games (1,000 to 200,000) against RandomBot, learns from each result, and the program prints the win rate against RandomBot before and after, the time taken and the number of positions in the notebook.
- 5: shows the last 5 saved games, summary stats and a leaderboard.
- 6: checks that a JDBC connection to MySQL can be opened. It prints a clean message if MySQL is not available.
- 0: exit.

## Team

Rank 1 = hardest.

| Member | Name | Area | Classes | Rank |
|---|---|---|---|---|
| 2 | (name) | Players and first learning | `Player`, `RandomBot`, `LearningBot`, `QTable`, `Trainer` (5) | 1 (hardest) |
| 4 | (name) | Menu, input and stats | `Main`, `ConsoleIO`, `HumanPlayer`, `ReportService` (4) | 2 |
| 1 | (name) | Game engine | `Disc`, `Board`, `GameSession`, `InvalidMoveException` (4) | 3 |
| 3 | (name) | Saving games | `GameRecord`, `GameFileStore`, `DBConnection`, `GameDao` (4) | 4 (easiest) |

## Package structure

- `com.zerosum`: root, holds `Main` (entry point and menu).
- `app`: `ConsoleIO`, reading and printing at the terminal.
- `game`: `Disc`, `Board`, `GameSession`, the Connect Four rules and one game.
- `player`: `Player`, `HumanPlayer`, `RandomBot`, `LearningBot`.
- `learning`: `QTable` (the notebook of scores) and `Trainer` (practice and evaluation).
- `model`: `GameRecord`, one finished game.
- `io`: `GameFileStore`, saves and loads games in a text file.
- `db`: `DBConnection`, a JDBC connection check; `GameDao`, inserts finished games into MySQL.
- `service`: `ReportService`, summary and leaderboard.
- `exception`: `InvalidMoveException`.

## Data model

One line in `data/games.txt` per game:

```
player1;player2;winner;result;totalMoves;playedAt
```

`winner` is empty for a draw.

## Setup and run

Requirements: JDK 21 and Maven. MySQL is NOT needed for milestone 1. Option 6 only checks a connection if `config/db-config.txt` exists. Copy it from `config/db-config.example.txt` and fill in your details. Never commit `config/db-config.txt`.

From inside `ce3-prototype`:

```
mvn -q compile exec:java
mvn -q exec:java "-Dexec.mainClass=com.zerosum.ManualTestRunner" "-Dexec.classpathScope=test"
bash ../scripts/check_handout.sh src/main/java
```

The first line runs the program, the second runs the tests, the third checks the handout rules. If `mvn` is not on your PATH, use the full path to Maven instead.

## Current status (25 Nov 2026)

- Compile: PASS
- Handout check: PASS (16 class files, 0 unused)
- Tests: 10/10 PASS
- Practice, 20,000 games: win rate vs RandomBot 37.5% -> 58.5% in 248 ms
- Save and history: verified
- Database check without MySQL: prints a clean "Database not available" message with SQL state 08001

## Pending work (next milestones)

- Parallel training with a thread pool (`ExecutorService`, `Callable`/`Future`, synchronized notebook).
- Save games, moves, training runs and evaluations in MySQL (5 tables, DAOs, transactions).
- Save the notebook to a file.
- Reports with Streams and CSV export.
- Admin menu.
- Target: 30+ classes.

The full design already exists in the parent folder (`prd.md`).

## AI use

The team used an AI assistant for this project. Each member's own contribution is listed in `docs/CE3_Team_Work.pdf` (last page) and is visible in the commit history.
