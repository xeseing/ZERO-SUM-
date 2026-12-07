package com.zerosum;

import com.zerosum.app.ConsoleIO;
import com.zerosum.db.DBConnection;
import com.zerosum.db.GameDao;
import com.zerosum.game.Board;
import com.zerosum.game.Disc;
import com.zerosum.game.GameSession;
import com.zerosum.io.GameFileStore;
import com.zerosum.learning.QTable;
import com.zerosum.learning.Trainer;
import com.zerosum.model.GameRecord;
import com.zerosum.player.HumanPlayer;
import com.zerosum.player.LearningBot;
import com.zerosum.player.Player;
import com.zerosum.player.RandomBot;
import com.zerosum.service.ReportService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Entry point: builds every object once, then runs the text menu. Each menu choice is one short private method.
public class Main {

    private static final int TEST_GAMES = 200;
    private static final int MIN_PRACTICE_GAMES = 1000;
    private static final int MAX_PRACTICE_GAMES = 200000;
    private static final int HISTORY_SIZE = 5;

    private final ConsoleIO io;
    private final GameFileStore store;
    private final DBConnection db;
    private final GameDao dao;
    private final QTable table;
    private final Trainer trainer;
    private final ReportService reports;

    public Main(ConsoleIO io, GameFileStore store, DBConnection db, QTable table, Trainer trainer,
                ReportService reports) {
        this.io = io;
        this.store = store;
        this.db = db;
        this.dao = new GameDao(db);
        this.table = table;
        this.trainer = trainer;
        this.reports = reports;
    }

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO();
        QTable table = new QTable(Board.DEFAULT_COLS);
        Main app = new Main(io, new GameFileStore(GameFileStore.DEFAULT_PATH),
                new DBConnection(DBConnection.DEFAULT_CONFIG), table, new Trainer(table), new ReportService());
        try {
            app.runMenu();
        } catch (IllegalStateException e) {
            // End of input is a normal way to leave; any other IllegalStateException is a real bug, so let it surface.
            if (!ConsoleIO.INPUT_CLOSED.equals(e.getMessage())) {
                throw e;
            }
            io.println("");
        }
        io.println("Goodbye.");
    }

    private void runMenu() {
        while (true) {
            printMenu();
            int choice = io.readInt("Choose: ", 0, 6);
            switch (choice) {
                case 1:
                    playVsFriend();
                    break;
                case 2:
                    playVsBot(new RandomBot("RandomBot"));
                    break;
                case 3:
                    playVsBot(newPlayingLearningBot());
                    break;
                case 4:
                    practice();
                    break;
                case 5:
                    showHistory();
                    break;
                case 6:
                    checkDatabase();
                    break;
                default:
                    // 0 = Exit (readInt allows nothing else).
                    return;
            }
        }
    }

    private void printMenu() {
        io.println("");
        io.println("=== ZERO-SUM (milestone 1) ===");
        io.println("1 Play vs a friend");
        io.println("2 Play vs RandomBot");
        io.println("3 Play vs LearningBot");
        io.println("4 Let LearningBot practice");
        io.println("5 Game history and stats");
        io.println("6 Check database connection (MySQL planned)");
        io.println("0 Exit");
    }

    // ';' separates the fields in data/games.txt, so a name must not contain it: we replace it with ','.
    private String readName(String prompt) {
        return io.readNonEmpty(prompt).replace(';', ',');
    }

    // Exploration off, and learn() is never called, so playing people does not change the notebook.
    private Player newPlayingLearningBot() {
        LearningBot bot = new LearningBot("LearningBot", table);
        bot.setEpsilon(0.0);
        return bot;
    }

    private void playVsFriend() {
        Player first = new HumanPlayer(readName("Player 1 name (X): "), io);
        Player second = new HumanPlayer(readName("Player 2 name (O): "), io);
        playAndSave(first, second);
    }

    private void playVsBot(Player bot) {
        Player human = new HumanPlayer(readName("Your name: "), io);
        int order = io.readInt("Who moves first? 1 = you, 2 = " + bot.getName() + ": ", 1, 2);
        if (order == 1) {
            playAndSave(human, bot);
        } else {
            playAndSave(bot, human);
        }
    }

    private void playAndSave(Player first, Player second) {
        Board board = new Board(Board.DEFAULT_ROWS, Board.DEFAULT_COLS, Board.DEFAULT_WIN_LENGTH);
        GameSession session = new GameSession(board, first, second);
        session.setOnMove(b -> io.println(b.render()));
        io.println(first.getName() + " plays X and moves first, " + second.getName() + " plays O.");
        io.println(board.render());
        Disc winner = session.play();
        String winnerName = winnerName(winner, first, second);
        if (winnerName == null) {
            io.println("Draw: the board is full.");
        } else {
            io.println(winnerName + " wins!");
        }
        // withNano(0) drops the fractions of a second, so the history stays readable.
        String playedAt = LocalDateTime.now().withNano(0).toString();
        saveGame(new GameRecord(first.getName(), second.getName(), winnerName,
                resultCode(winner), session.getMoveCount(), playedAt));
    }

    // null means a draw.
    private static String winnerName(Disc winner, Player first, Player second) {
        if (winner == Disc.X) {
            return first.getName();
        }
        if (winner == Disc.O) {
            return second.getName();
        }
        return null;
    }

    private static String resultCode(Disc winner) {
        if (winner == Disc.X) {
            return GameRecord.P1_WIN;
        }
        if (winner == Disc.O) {
            return GameRecord.P2_WIN;
        }
        return GameRecord.DRAW;
    }

    // A file problem must not end the program: show it and go back to the menu.
    private void saveGame(GameRecord game) {
        try {
            store.save(game);
            io.println("Saved to " + store.getPath());
        } catch (IOException e) {
            io.println("Could not save: " + e.getMessage());
        }
        // Separate try: the file copy is kept even if MySQL is down.
        try {
            dao.save(game);
            io.println("Saved to MySQL");
        } catch (SQLException e) {
            io.println("Could not save to MySQL: " + e.getMessage());
        }
    }

    private void practice() {
        int games = io.readInt("Practice games (" + MIN_PRACTICE_GAMES + "-" + MAX_PRACTICE_GAMES + "): ",
                MIN_PRACTICE_GAMES, MAX_PRACTICE_GAMES);
        io.println("Win rate vs RandomBot before: " + ReportService.percent(trainer.evaluate(TEST_GAMES)) + "%");
        long start = System.currentTimeMillis();
        int played = trainer.practice(games);
        long elapsed = System.currentTimeMillis() - start;
        io.println("Practised " + played + " games in " + elapsed + " ms.");
        io.println("Win rate vs RandomBot after: " + ReportService.percent(trainer.evaluate(TEST_GAMES)) + "%");
        io.println("Positions in notebook: " + table.size());
    }

    private void showHistory() {
        List<GameRecord> games;
        try {
            games = store.loadAll();
        } catch (IOException e) {
            io.println("Could not read " + store.getPath() + ": " + e.getMessage());
            return;
        }
        // Reported before the empty check, so a file with only corrupt lines is not silently "empty".
        if (store.getSkippedLines() > 0) {
            io.println("Skipped " + store.getSkippedLines() + " corrupt line(s) in " + store.getPath() + ".");
        }
        if (games.isEmpty()) {
            io.println("No games saved yet.");
            return;
        }
        io.println("Last games:");
        for (GameRecord game : games.subList(Math.max(0, games.size() - HISTORY_SIZE), games.size())) {
            io.println(game.toString());
        }
        io.println("Stats:");
        reports.summary(games).forEach(io::println);
        io.println("Leaderboard:");
        reports.leaderboard(games).forEach(io::println);
    }

    // Phase 1 only proves JDBC works; a missing MySQL or config file is reported, never a crash.
    private void checkDatabase() {
        try {
            io.println(db.describe());
        } catch (SQLException e) {
            io.println("Database not available: " + e.getMessage());
            io.println("SQL state: " + e.getSQLState() + ", error code: " + e.getErrorCode());
        }
    }
}
