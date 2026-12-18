package com.zerosum.player;

import com.zerosum.app.ConsoleIO;
import com.zerosum.game.Board;
import com.zerosum.game.Disc;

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
