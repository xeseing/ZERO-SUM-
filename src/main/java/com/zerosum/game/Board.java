package com.zerosum.game;

import com.zerosum.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int DEFAULT_ROWS = 4;
    public static final int DEFAULT_COLS = 5;
    public static final int DEFAULT_WIN_LENGTH = 4;

    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

    private final int rows;
    private final int cols;
    private final int winLength;
    private final Disc[][] cells;

    public Board(int rows, int cols, int winLength) { // constructor
        if (rows <= 0 || cols <= 0 || winLength <= 0 || winLength > Math.max(rows, cols)) { // game rules validation
            throw new IllegalArgumentException(
                    "Invalid board size: rows=" + rows + ", cols=" + cols + ", winLength=" + winLength);
        }
        this.rows = rows; // field -> parameter (constructor)
        this.cols = cols;
        this.winLength = winLength;
        this.cells = new Disc[rows][cols]; // creates 2D array for board
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = Disc.EMPTY; // reach to every r nd c and fill empty disc
            }
        }
    }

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

        int row = rows - 1;

        // occupied or not
        while (cells[row][col] != Disc.EMPTY) {
            row--; // if  occ , then move up
        }
        cells[row][col] = disc; // disc into next khaali one
    }

    // column exists and top is full
    public boolean isValid(int column) {
        return column >= 1 && column <= cols && cells[0][column - 1] == Disc.EMPTY;
    }

    // where a disc can enter
    public List<Integer> validColumns() {
        List<Integer> valid = new ArrayList<>();
        for (int column = 1; column <= cols; column++) {
            if (isValid(column)) {
                valid.add(column);
            }
        }
        return valid;
    }
    // 4 discs in a row (winning rule)
    public boolean hasWon(Disc disc) {
        if (disc == Disc.EMPTY) {
            return false;
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                for (int[] direction : DIRECTIONS) {
                    if (lineFrom(r, c, direction[0], direction[1], disc)) { // anywhere on board 4 dics in straight line.(win)
                        return true;
                    }
                }
            }
        }
        return false; // loss
    }

    private boolean lineFrom(int row, int col, int rowStep, int colStep, Disc disc) {
        for (int i = 0; i < winLength; i++) {
            int r = row + i * rowStep;
            int c = col + i * colStep;
            if (r < 0 || r >= rows || c < 0 || c >= cols || cells[r][c] != disc) { // dics in one straight line()
                return false;
            }
        }
        return true;
    }

    public boolean isFull() {
        return validColumns().isEmpty(); // list of columns that can still accept a disc.
    }

    public int getCols() {
        return cols; // number of columns in board
    }

    // gives curr board textID (learning Bot can lookup)
    public String keyFor(Disc mover) {
        if (mover == Disc.EMPTY) {
            throw new IllegalArgumentException("Mover must be X or O"); // wheter the value passed isn’t EMPTY
        }
        StringBuilder key = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            if (r > 0) {
                key.append('|'); // | MARKS A ROW BREAK FOR leaning bawt
            }
            for (int c = 0; c < cols; c++) {
                key.append(keyChar(cells[r][c], mover)); // gets dics in that sq
            }
        }
        return key.toString();
    }

    // for leaning bot lookup
    private char keyChar(Disc cell, Disc mover) { // board charater -> one character
        if (cell == Disc.EMPTY) {
            return '.';
        }
        return cell == mover ? 'M' : 'O'; // if this is my disc -> M otherwise O(opponent)
    }


    // to show board in terminal
    public String render() { // board -> text representation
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
