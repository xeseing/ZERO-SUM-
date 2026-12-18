package com.zerosum.player;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;
import com.zerosum.learning.QTable;

import java.util.ArrayList;
import java.util.List;

public class LearningBot implements Player {
    public static final double ALPHA = 0.1;

    public static final double DISCOUNT = 0.9;

    private final String name;
    private final QTable table;

    private double epsilon = 0.0;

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

    public void learn(double result) {
        int count = keys.size();
        for (int i = 0; i < count; i++) {
            int movesAfter = count - 1 - i;
            double target = result * Math.pow(DISCOUNT, movesAfter);
            table.update(keys.get(i), columns.get(i), target, ALPHA);
        }
        forget();
    }

    public void forget() {
        keys.clear();
        columns.clear();
    }

    @Override
    public String getName() {
        return name;
    }
}
