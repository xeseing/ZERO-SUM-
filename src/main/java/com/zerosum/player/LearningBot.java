package com.zerosum.player;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;
import com.zerosum.learning.QTable;

import java.util.ArrayList;
import java.util.List;

// The bot that teaches itself: picks moves from the shared Q-table notebook and updates it after a game.
// One object per game, so its move history always belongs to exactly one game; only the QTable is shared.
public class LearningBot implements Player {

    // Learning rate: how far one game pulls a score towards its target.
    public static final double ALPHA = 0.1;
    // The last move gets the full reward; each earlier move 0.9 times less, because it was further from the result.
    public static final double DISCOUNT = 0.9;

    private final String name;
    private final QTable table;
    // Chance of a random move. Above 0 only in practice, so the bot also tries columns it does not rate yet.
    private double epsilon = 0.0;
    // Position key and column of each move made this game, in order (same index = same move).
    private final List<String> keys = new ArrayList<>();
    private final List<Integer> columns = new ArrayList<>();

    public LearningBot(String name, QTable table) {
        this.name = name;
        this.table = table;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
    }

    @Override
    public int chooseMove(Board board, Disc me) {
        String key = board.keyFor(me);
        int column;
        if (Math.random() < epsilon) {
            column = RandomBot.randomColumn(board);
        } else {
            column = bestColumn(board, key);
        }
        keys.add(key);
        columns.add(column);
        return column;
    }

    // Highest-scoring legal column. Ties are broken at random: in a fresh all-zero notebook every column ties,
    // and always taking the first would make the bot play column 1 forever and never learn anything else.
    private int bestColumn(Board board, String key) {
        double[] scores = table.scoresFor(key);
        List<Integer> best = new ArrayList<>();
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int column : board.validColumns()) {
            double score = scores[column - 1];
            if (score > bestScore) {
                bestScore = score;
                best.clear();
            }
            if (score == bestScore) {
                best.add(column);
            }
        }
        return best.get((int) (Math.random() * best.size()));
    }

    // context.md section 4: for move i, k = moves made after it; target = result * DISCOUNT^k; then Q moves towards it.
    // result is +1 win, -1 loss, 0 draw, seen from this bot.
    public void learn(double result) {
        int count = keys.size();
        for (int i = 0; i < count; i++) {
            int movesAfter = count - 1 - i;
            double target = result * Math.pow(DISCOUNT, movesAfter);
            table.update(keys.get(i), columns.get(i), target, ALPHA);
        }
        forget();
    }

    // Drops the history without learning (evaluation games must not change the notebook).
    public void forget() {
        keys.clear();
        columns.clear();
    }

    @Override
    public String getName() {
        return name;
    }
}
