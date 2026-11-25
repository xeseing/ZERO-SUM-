package com.zerosum.player;

import com.zerosum.app.ConsoleIO;
import com.zerosum.game.Board;
import com.zerosum.game.Disc;

// A person at the keyboard. Checks the column itself, so GameSession never has to report a bad move.
public class HumanPlayer implements Player {

    private final String name;
    private final ConsoleIO io;

    public HumanPlayer(String name, ConsoleIO io) {
        this.name = name;
        this.io = io;
    }

    @Override
    public int chooseMove(Board board, Disc me) {
        String prompt = name + " (" + me.getSymbol() + "), choose a column (1-" + board.getCols() + "): ";
        while (true) {
            // readInt already guarantees the range; only a full column is left to check.
            int column = io.readInt(prompt, 1, board.getCols());
            if (board.isValid(column)) {
                return column;
            }
            io.println("Column " + column + " is full");
        }
    }

    @Override
    public String getName() {
        return name;
    }
}
