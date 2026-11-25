# ZERO-SUM

**A Self-Learning Connect Four Engine Using Reinforcement Learning and Parallel Self-Play**

Programming in Java (25CSE0202) · Chitkara University · CE-III Project Milestone

A terminal Connect Four game in plain Java. Besides playing against a friend or a random bot, you can let a **learning bot** practise by itself and watch its win rate go up. The bot is taught with Q-learning, with no machine-learning library: it only ever sees the result of a game (win, draw or loss).

> **This repository is milestone 1: a working skeleton.** The game, the first version of the learning bot and file saving all run. Parallel training and MySQL storage are planned next. See [Roadmap](#roadmap).

## Contents

- [What it does](#what-it-does)
- [How it works](#how-it-works)
- [Quick start](#quick-start)
- [Project structure](#project-structure)
- [Java concepts used](#java-concepts-used)
- [Tests](#tests)
- [Status](#status)
- [Roadmap](#roadmap)
- [Team](#team)

## What it does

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

| Option | What happens |
|---|---|
| 1 | Two people play at the same terminal. |
| 2 | You play against a bot that picks a random free column. |
| 3 | You play against the learning bot. It plays its best known move and does not learn while playing you. |
| 4 | The learning bot plays thousands of practice games against `RandomBot`. The program prints its win rate before and after, the time taken and the size of its notebook. |
| 5 | Shows the last 5 saved games, results per type and a leaderboard of win rates. |
| 6 | Tries to open a JDBC connection to MySQL and prints the server and driver. Without MySQL it prints a clear message and carries on. |

Every finished game in options 1 to 3 is saved to `data/games.txt`. Wrong input (letters, empty lines, out-of-range numbers, a full column) is asked again and never crashes the program.

A game looks like this (5 columns by 4 rows, four in a row wins):

```
 1 2 3 4 5
 . . . . .
 . . . . .
 . O . . .
 X X X . O
```

A practice run looks like this:

```
Practice games (1000-200000): 20000
Win rate vs RandomBot before: 37.5%
Practised 20000 games in 248 ms.
Win rate vs RandomBot after: 58.5%
Positions in notebook: 76973
```

The exact numbers change from run to run because the bot and its opponent make random moves. After 20,000 practice games we see a win rate of roughly 55 to 60%, from roughly 35 to 45% untrained.

## How it works

### One game

```
Main ──► ConsoleIO                 reads names and menu choices
  │
  ├──► HumanPlayer / RandomBot / LearningBot     the two players (all implement Player)
  ▼
GameSession.play()                 asks a player, drops a disc, checks win or draw, repeats
  ├──► Player.chooseMove()         a human, a random bot or the learning bot answers
  └──► Board                       drop(), hasWon(), isFull()
  ▼
Main prints the result ──► GameFileStore.save(GameRecord) ──► data/games.txt
```

`GameSession` only knows the `Player` interface, so any new kind of player plugs in without changing the game loop. It never prints; the menu passes in a lambda that draws the board.

### How the bot learns

The bot keeps a **notebook** (`QTable`): a `HashMap` from a board position to one score per column. To move, it plays the column with the highest score, and now and then a random one so that it explores.

After each game, every move the bot made is pulled towards the result:

```
target = result × 0.9^k        result: +1 win, 0 draw, -1 loss; k = moves made after this one
Q      = Q + 0.1 × (target − Q)
```

The last move gets the full reward and earlier moves get a little less. The board position is written from the mover's point of view (`M` = my disc, `O` = opponent), so one notebook serves both X and O.

`Trainer` plays the practice games against `RandomBot` and then measures the result with 200 test games where exploring is switched off.

## Quick start

**Requirements:** JDK 21 and Maven. MySQL is **not** needed for milestone 1.

```bash
git clone https://github.com/xeseing/ZERO-SUM-.git
cd ZERO-SUM-

mvn -q compile exec:java
```

If `mvn` is not on your PATH, use the full path to your Maven installation instead.

**Database check (optional).** Copy `config/db-config.example.txt` to `config/db-config.txt`, fill in your MySQL URL, user and password, then pick option 6. Never commit `config/db-config.txt`; it is git-ignored.

**Saved games** are written to `data/games.txt` (the `data/` folder must exist; it is included).

## Project structure

```
src/main/java/com/zerosum/
├── Main.java                 entry point and menu
├── app/
│   └── ConsoleIO.java        the only class that reads the keyboard
├── game/
│   ├── Disc.java             enum: EMPTY, X, O
│   ├── Board.java            grid, drop, win check, drawing, position key
│   └── GameSession.java      runs one game between two players
├── player/
│   ├── Player.java           interface every player implements
│   ├── HumanPlayer.java      a person at the keyboard
│   ├── RandomBot.java        plays any free column
│   └── LearningBot.java      plays the best-scored column and learns
├── learning/
│   ├── QTable.java           the notebook: position -> scores
│   └── Trainer.java          practice games and win-rate measurement
├── model/
│   └── GameRecord.java       one finished game as data
├── io/
│   └── GameFileStore.java    saves and loads games as text lines
├── db/
│   └── DBConnection.java     JDBC connection check
├── service/
│   └── ReportService.java    summary and leaderboard with Streams
└── exception/
    └── InvalidMoveException.java

src/test/java/com/zerosum/ManualTestRunner.java    the tests
scripts/check_handout.sh      checks that only allowed Java features are used
sql/schema.sql                the table planned for the MySQL step
docs/CE3_Team_Work.pdf        team work, rubric map and viva notes
```

**Data format.** One line per game in `data/games.txt`:

```
player1;player2;winner;result;totalMoves;playedAt
Ann;RandomBot;RandomBot;P2_WIN;10;2026-11-25T00:00:20
```

`winner` is empty for a draw. A line that cannot be read is skipped and counted, never a crash.

## Java concepts used

| Concept | Where |
|---|---|
| Classes, constructors, encapsulation, `static` and `final` | all classes; `Board`, `GameRecord` |
| Interface and polymorphism | `Player` implemented by `HumanPlayer`, `RandomBot`, `LearningBot` |
| Enum | `Disc` |
| Two-dimensional array, `StringBuilder` | `Board` |
| Collections: `HashMap`, `ArrayList`, `TreeMap` | `QTable`, `Board`, `LearningBot`, `GameFileStore`, `ReportService` |
| Exceptions: custom checked, `try`/`catch`, unchecked | `InvalidMoveException`, `ConsoleIO`, `GameSession`, `GameFileStore` |
| File I/O with try-with-resources | `GameFileStore` (`BufferedWriter`, `BufferedReader`), `DBConnection` |
| JDBC | `DBConnection` (`DriverManager`, `DatabaseMetaData`) |
| Lambdas and functional interfaces | `Consumer<Board>` in `GameSession`, used by `Main` |
| Streams and `Comparator` | `ReportService` |

Only features from the course handout are used. `scripts/check_handout.sh` enforces this: no `Scanner`, no `java.util.Random`, and only allowed imports.

## Tests

There is no JUnit (it is not in the course handout). `ManualTestRunner` is a normal class with a `main` method that prints `PASS` or `FAIL` for each test:

```bash
mvn -q exec:java "-Dexec.mainClass=com.zerosum.ManualTestRunner" "-Dexec.classpathScope=test"
bash scripts/check_handout.sh src/main/java
```

| Test | Checks |
|---|---|
| T-01 | Four in a column wins; three does not |
| T-02 | Horizontal and both diagonal wins |
| T-03 | A full board with no line is a draw |
| T-04 | Dropping in a full column throws `InvalidMoveException` |
| T-05 | Columns 0 and 99 throw `InvalidMoveException` |
| T-06 | The same position gives the same key for X and for O |
| T-07 | The learning rule matches a hand calculation |
| T-08 | Summary and leaderboard are correct on a hand-made list |
| T-09 | Saving and loading games gives the same data; a corrupt line is skipped |
| T-10 | Practice raises the win rate against `RandomBot` |

## Status

| Check | Result |
|---|---|
| Compile | PASS |
| Handout check | PASS: 16 class files, none unused |
| Tests | 10 of 10 PASS |
| Practice, 20,000 games | win rate against `RandomBot` goes from about 40% to about 58% in under half a second |
| Save and history | works |
| Database check without MySQL | prints "Database not available" with SQL state 08001, no crash |

## Roadmap

- Parallel practice on a thread pool (`ExecutorService`, `Callable`, `Future`) with a `synchronized` notebook.
- Save games, moves, training runs and test results in MySQL: five tables, one DAO per table, transactions and `PreparedStatement`.
- Save the notebook to a file so training survives a restart.
- More reports with CSV export, and an admin menu.
- Grow to 30 or more classes.

## Team

| Member | Name | Part | Classes |
|---|---|---|---|
| 1 | | Game engine | `Disc`, `Board`, `GameSession`, `InvalidMoveException` |
| 2 | | Players and first learning | `Player`, `RandomBot`, `LearningBot`, `QTable`, `Trainer` |
| 3 | | Saving games | `GameRecord`, `GameFileStore`, `DBConnection` |
| 4 | | Menu, input and stats | `Main`, `ConsoleIO`, `HumanPlayer`, `ReportService` |

## AI use

The team used an AI assistant while building this project. Each member is responsible for understanding and explaining their own classes; each member's own contributions are listed in `docs/CE3_Team_Work.pdf` and visible in the commit history.
