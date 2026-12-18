package com.zerosum.player;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;

import java.util.List;

public class RandomBot implements Player {
    private final String name;

    public RandomBot(String name) {
        this.name = name;
    }

    @Override
    public int chooseMove(Board board, Disc me) {
        return randomColumn(board);
    }

    public static int randomColumn(Board board) {
        List<Integer> valid = board.validColumns();
        return valid.get((int) (Math.random() * valid.size()));
    }

    @Override
    public String getName() {
        return name;
    }
}
