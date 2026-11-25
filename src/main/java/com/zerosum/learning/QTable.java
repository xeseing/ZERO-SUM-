package com.zerosum.learning;

import java.util.HashMap;
import java.util.Map;

// The bot's notebook: one score per column for every position seen. Phase 1 runs on one thread, so no locking yet.
public class QTable {

    private final int columns;
    // Key = Board.keyFor(mover); value index = column - 1.
    private final Map<String, double[]> notebook = new HashMap<>();

    public QTable(int columns) {
        if (columns <= 0) {
            throw new IllegalArgumentException("Column count must be positive: " + columns);
        }
        this.columns = columns;
    }

    public int getColumns() {
        return columns;
    }

    // A COPY of one position's scores (all zeros if never seen), so a caller cannot change the notebook by accident.
    public double[] scoresFor(String key) {
        double[] row = notebook.get(key);
        if (row == null) {
            return new double[columns];
        }
        return row.clone();
    }

    // The Q-learning step for one 1-based column: Q = Q + alpha * (target - Q).
    // ponytail: no synchronized; add it to every method when the planned thread pool shares this table.
    public void update(String key, int column, double target, double alpha) {
        double[] row = notebook.get(key);
        if (row == null) {
            row = new double[columns];
            notebook.put(key, row);
        }
        int index = column - 1;
        row[index] = row[index] + alpha * (target - row[index]);
    }

    public int size() {
        return notebook.size();
    }
}
