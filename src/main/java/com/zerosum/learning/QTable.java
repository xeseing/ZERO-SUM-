package com.zerosum.learning;

import java.util.HashMap;
import java.util.Map;

public class QTable {
    private final int columns;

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

    public double[] scoresFor(String key) {
        double[] row = notebook.get(key);
        if (row == null) {
            return new double[columns];
        }
        return row.clone();
    }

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
