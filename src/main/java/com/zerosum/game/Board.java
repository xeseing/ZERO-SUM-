package com.zerosum.game;

import com.zerosum.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.List;

// The Connect Four grid, the only way to change it (drop) and the rules that read it (valid moves, win, full).
// Prototype simplification: the full project keeps the rules in a separate GameRules class; here they live in Board.
// Coordinates: public column numbers are 1-based (what the user types); cells is 0-based with row 0 = TOP row.
public class Board {

    public static final int DEFAULT_ROWS = 4;
    public static final int DEFAULT_COLS = 5;
    public static final int DEFAULT_WIN_LENGTH = 4;

    // Right, down, down-right, down-left. The other four directions are the same lines read backwards.
    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

    private final int rows;
    private final int cols;
    private final int winLength;
    private final Disc[][] cells;

    public Board(int rows, int cols, int winLength) {
        // A win length longer than both sides could never be reached, so every game would be a draw.
        if (rows <= 0 || cols <= 0 || winLength <= 0 || winLength > Math.max(rows, cols)) {
            throw new IllegalArgumentException(
                    "Invalid board size: rows=" + rows + ", cols=" + cols + ", winLength=" + winLength);
        }
        this.rows = rows;
        this.cols = cols;
        this.winLength = winLength;
        this.cells = new Disc[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = Disc.EMPTY;
            }
        }
    }

    // Drops a disc into a 1-based column. Checked exception, so every caller must decide what a bad move means.
    public void drop(int column, Disc disc) throws InvalidMoveException {
        if (disc == Disc.EMPTY) {
            throw new IllegalArgumentException("Cannot drop an EMPTY disc");
        }
        if (column < 1 || column > cols) {
            throw new InvalidMoveException("Column " + column + " is out of range (1-" + cols + ")");
        }
        if (!isValid(column)) {
            throw new InvalidMoveException("Column " + column + " is full");
        }
        int col = column - 1;
        // Gravity: start at the bottom and climb to the first empty cell. isValid guaranteed the top one is empty.
        int row = rows - 1;
        while (cells[row][col] != Disc.EMPTY) {
            row--;
        }
        cells[row][col] = disc;
    }

    // A column is playable when it exists and its top cell is still empty.
    public boolean isValid(int column) {
        return column >= 1 && column <= cols && cells[0][column - 1] == Disc.EMPTY;
    }

    public List<Integer> validColumns() {
        List<Integer> valid = new ArrayList<>();
        for (int column = 1; column <= cols; column++) {
            if (isValid(column)) {
                valid.add(column);
            }
        }
        return valid;
    }

    // Looks for winLength discs in a line starting at any cell, in each of the four directions.
    public boolean hasWon(Disc disc) {
        if (disc == Disc.EMPTY) {
            return false;
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                for (int[] direction : DIRECTIONS) {
                    if (lineFrom(r, c, direction[0], direction[1], disc)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean lineFrom(int row, int col, int rowStep, int colStep, Disc disc) {
        for (int i = 0; i < winLength; i++) {
            int r = row + i * rowStep;
            int c = col + i * colStep;
            if (r < 0 || r >= rows || c < 0 || c >= cols || cells[r][c] != disc) {
                return false;
            }
        }
        return true;
    }

    public boolean isFull() {
        return validColumns().isEmpty();
    }

    public int getCols() {
        return cols;
    }

    // Position key from the mover's point of view: M = mover, O = opponent, . = empty.
    // X-to-move and O-to-move in colour-swapped positions give the same key, so one notebook serves both sides.
    // Rows are joined with '|' so boards of different shapes never share a key.
    public String keyFor(Disc mover) {
        if (mover == Disc.EMPTY) {
            throw new IllegalArgumentException("Mover must be X or O");
        }
        StringBuilder key = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            if (r > 0) {
                key.append('|');
            }
            for (int c = 0; c < cols; c++) {
                key.append(keyChar(cells[r][c], mover));
            }
        }
        return key.toString();
    }

    private char keyChar(Disc cell, Disc mover) {
        if (cell == Disc.EMPTY) {
            return '.';
        }
        return cell == mover ? 'M' : 'O';
    }

    // Plain ASCII: column numbers on top so the user knows what to type, then one line per row.
    public String render() {
        StringBuilder out = new StringBuilder();
        for (int column = 1; column <= cols; column++) {
            out.append(' ').append(column);
        }
        out.append('\n');
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                out.append(' ').append(cells[r][c].getSymbol());
            }
            out.append('\n');
        }
        return out.toString();
    }
}
