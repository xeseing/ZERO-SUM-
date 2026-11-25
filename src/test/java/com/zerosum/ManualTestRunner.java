package com.zerosum;

import com.zerosum.exception.InvalidMoveException;
import com.zerosum.game.Board;
import com.zerosum.game.Disc;
import com.zerosum.io.GameFileStore;
import com.zerosum.learning.QTable;
import com.zerosum.learning.Trainer;
import com.zerosum.model.GameRecord;
import com.zerosum.player.LearningBot;
import com.zerosum.service.ReportService;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

// Runs the prototype's checks without JUnit: one PASS/FAIL line per test, exit code 1 if any test fails.
public class ManualTestRunner {

    private static final double TOLERANCE = 1e-9;
    // Fixed name, emptied at the start of every run (deleting it would need a class the handout does not name).
    private static final String T09_PATH = "data/t09-games.txt";

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        run("T-01 vertical win", ManualTestRunner::t01);
        run("T-02 horizontal and both diagonals", ManualTestRunner::t02);
        run("T-03 full board without a line is a draw", ManualTestRunner::t03);
        run("T-04 drop in a full column throws InvalidMoveException", ManualTestRunner::t04);
        run("T-05 columns 0 and 99 throw InvalidMoveException", ManualTestRunner::t05);
        run("T-06 keyFor(X) equals keyFor(O) on the colour-swapped board", ManualTestRunner::t06);
        run("T-07 learning rule: last move 0.1, first move 0.09", ManualTestRunner::t07);
        run("T-08 summary and leaderboard", ManualTestRunner::t08);
        run("T-09 game file round trip skips a corrupt line", ManualTestRunner::t09);
        run("T-10 practice raises the win rate vs RandomBot", ManualTestRunner::t10);

        System.out.println("TESTS: " + passed + "/" + (passed + failed) + " passed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // Each test gets its own try/catch, so one crash cannot hide the other results.
    private static void run(String name, Callable<Boolean> test) {
        try {
            if (test.call()) {
                passed++;
                System.out.println("PASS " + name);
            } else {
                failed++;
                System.out.println("FAIL " + name);
            }
        } catch (Exception e) {
            failed++;
            System.out.println("FAIL " + name + " (" + e + ")");
        }
    }

    private static Board newBoard() {
        return new Board(4, 5, 4);
    }

    private static void dropAll(Board board, Disc disc, int... columns) throws InvalidMoveException {
        for (int column : columns) {
            board.drop(column, disc);
        }
    }

    // The exception message, or null if the drop was (wrongly) accepted.
    private static String invalidMessage(Board board, int column) {
        try {
            board.drop(column, Disc.X);
            return null;
        } catch (InvalidMoveException e) {
            return e.getMessage();
        }
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < TOLERANCE;
    }

    private static boolean t01() throws InvalidMoveException {
        Board board = newBoard();
        dropAll(board, Disc.X, 1, 1, 1);
        boolean threeIsNotAWin = !board.hasWon(Disc.X);
        board.drop(1, Disc.X);
        return threeIsNotAWin && board.hasWon(Disc.X) && !board.hasWon(Disc.O);
    }

    private static boolean t02() throws InvalidMoveException {
        Board flat = newBoard();
        dropAll(flat, Disc.X, 1, 2, 3, 4);
        // "/" diagonal: O discs lift X one row higher in each column to the right.
        Board up = newBoard();
        dropAll(up, Disc.O, 2, 3, 3, 4, 4, 4);
        dropAll(up, Disc.X, 1, 2, 3, 4);
        // "\" diagonal: the mirror image.
        Board down = newBoard();
        dropAll(down, Disc.O, 1, 1, 1, 2, 2, 3);
        dropAll(down, Disc.X, 4, 3, 2, 1);
        return flat.hasWon(Disc.X) && !flat.hasWon(Disc.O)
                && up.hasWon(Disc.X) && !up.hasWon(Disc.O)
                && down.hasWon(Disc.X) && !down.hasWon(Disc.O);
    }

    // Column shifts 0,0,1,1,0 plus alternating colours per column give no four in a row in any direction.
    private static boolean t03() throws InvalidMoveException {
        int[] shift = {0, 0, 1, 1, 0};
        Board board = newBoard();
        boolean emptyIsNotFull = !board.isFull();
        for (int column = 1; column <= 5; column++) {
            for (int level = 0; level < 4; level++) {
                Disc disc = (level + shift[column - 1]) % 2 == 0 ? Disc.X : Disc.O;
                board.drop(column, disc);
            }
        }
        return emptyIsNotFull && board.isFull() && !board.hasWon(Disc.X) && !board.hasWon(Disc.O);
    }

    private static boolean t04() throws InvalidMoveException {
        Board board = newBoard();
        dropAll(board, Disc.O, 1, 1, 1, 1);
        String message = invalidMessage(board, 1);
        return message != null && message.contains("full");
    }

    private static boolean t05() {
        Board board = newBoard();
        String low = invalidMessage(board, 0);
        String high = invalidMessage(board, 99);
        return low != null && low.contains("out of range") && high != null && high.contains("out of range");
    }

    private static boolean t06() throws InvalidMoveException {
        Board board = newBoard();
        board.drop(1, Disc.X);
        board.drop(2, Disc.O);
        board.drop(2, Disc.X);
        board.drop(3, Disc.O);
        Board swapped = newBoard();
        swapped.drop(1, Disc.O);
        swapped.drop(2, Disc.X);
        swapped.drop(2, Disc.O);
        swapped.drop(3, Disc.X);
        // The second check makes sure the key really depends on who moves.
        return board.keyFor(Disc.X).equals(swapped.keyFor(Disc.O))
                && !board.keyFor(Disc.X).equals(board.keyFor(Disc.O));
    }

    // One win after 2 moves: last move target 1 -> Q = 0.1 * 1 = 0.1; first move target 0.9 -> Q = 0.1 * 0.9 = 0.09.
    private static boolean t07() throws InvalidMoveException {
        QTable table = new QTable(5);
        LearningBot bot = new LearningBot("T07", table);
        bot.setEpsilon(0.0);
        Board board = newBoard();
        String firstKey = board.keyFor(Disc.X);
        int firstColumn = bot.chooseMove(board, Disc.X);
        board.drop(firstColumn, Disc.X);
        board.drop(firstColumn == 1 ? 2 : 1, Disc.O);
        String lastKey = board.keyFor(Disc.X);
        int lastColumn = bot.chooseMove(board, Disc.X);
        bot.learn(1.0);
        // History was cleared, so a second learn() must change nothing.
        bot.learn(1.0);
        return table.size() == 2
                && close(table.scoresFor(lastKey)[lastColumn - 1], 0.1)
                && close(table.scoresFor(firstKey)[firstColumn - 1], 0.09);
    }

    private static boolean t08() {
        List<GameRecord> games = new ArrayList<>();
        games.add(new GameRecord("Alice", "Bob", "Alice", GameRecord.P1_WIN, 9, null));
        games.add(new GameRecord("Bob", "Alice", "Alice", GameRecord.P2_WIN, 10, null));
        games.add(new GameRecord("Carol", "Bob", null, GameRecord.DRAW, 20, null));
        games.add(new GameRecord("Carol", "Alice", "Carol", GameRecord.P1_WIN, 7, null));
        games.add(new GameRecord("Dave", "Erin", "Dave", GameRecord.P1_WIN, 7, null));
        games.add(new GameRecord("Frank", "Erin", "Frank", GameRecord.P1_WIN, 11, null));
        games.add(new GameRecord("Erin", "Frank", "Frank", GameRecord.P2_WIN, 12, null));

        List<String> summary = new ArrayList<>();
        summary.add("Total games: 7");
        summary.add("DRAW: 1");
        summary.add("P1_WIN: 4");
        summary.add("P2_WIN: 2");
        // Frank before Dave: same rate, more wins. Bob before Erin: same rate and wins, name order.
        List<String> board = new ArrayList<>();
        board.add("Frank: games 2, wins 2, win rate 100.0%");
        board.add("Dave: games 1, wins 1, win rate 100.0%");
        board.add("Alice: games 3, wins 2, win rate 66.7%");
        board.add("Carol: games 2, wins 1, win rate 50.0%");
        board.add("Bob: games 3, wins 0, win rate 0.0%");
        board.add("Erin: games 3, wins 0, win rate 0.0%");

        ReportService reports = new ReportService();
        return reports.summary(games).equals(summary) && reports.leaderboard(games).equals(board);
    }

    private static boolean t09() throws IOException {
        // FileWriter without append empties the file, so every run starts from zero games.
        try (FileWriter writer = new FileWriter(T09_PATH)) {
            writer.write("");
        }
        List<GameRecord> saved = new ArrayList<>();
        saved.add(new GameRecord("Alice", "Bob", "Alice", GameRecord.P1_WIN, 7, "2026-11-24T10:00:05"));
        saved.add(new GameRecord("Bob", "LearningBot", "LearningBot", GameRecord.P2_WIN, 12, "2026-11-24T10:05:30"));
        saved.add(new GameRecord("Carol", "RandomBot", null, GameRecord.DRAW, 20, null));
        GameFileStore store = new GameFileStore(T09_PATH);
        for (GameRecord game : saved) {
            store.save(game);
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(T09_PATH, true))) {
            writer.write("this line is not a game");
            writer.newLine();
        }

        List<GameRecord> loaded = store.loadAll();
        if (loaded.size() != 3 || store.getSkippedLines() != 1) {
            return false;
        }
        for (int i = 0; i < saved.size(); i++) {
            if (!sameRecord(saved.get(i), loaded.get(i))) {
                return false;
            }
        }
        return loaded.get(2).getWinner() == null && loaded.get(2).getPlayedAt() == null;
    }

    private static boolean sameRecord(GameRecord a, GameRecord b) {
        return a.getPlayer1().equals(b.getPlayer1())
                && a.getPlayer2().equals(b.getPlayer2())
                && sameText(a.getWinner(), b.getWinner())
                && a.getResult().equals(b.getResult())
                && a.getTotalMoves() == b.getTotalMoves()
                && sameText(a.getPlayedAt(), b.getPlayedAt());
    }

    // equals() that also accepts two nulls (a draw has no winner).
    private static boolean sameText(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private static boolean t10() {
        QTable table = new QTable(5);
        Trainer trainer = new Trainer(table);
        double before = trainer.evaluate(200);
        int played = trainer.practice(20000);
        double after = trainer.evaluate(200);
        System.out.println("  T-10 win rate before " + ReportService.percent(before)
                + "%, after " + ReportService.percent(after) + "%, positions " + table.size());
        return played == 20000 && after > before;
    }
}
