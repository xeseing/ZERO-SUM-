package com.zerosum.player;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;

import java.util.List;

// The baseline opponent: any legal column, so a rising win rate against it shows the LearningBot really learned.
public class RandomBot implements Player {

    private final String name;

    public RandomBot(String name) {
        this.name = name;
    }

    @Override
    public int chooseMove(Board board, Disc me) {
        return randomColumn(board);
    }

    // Shared with LearningBot for its exploration moves. Math.random() is in java.lang, so no extra class is needed.
    public static int randomColumn(Board board) {
        List<Integer> valid = board.validColumns();
        return valid.get((int) (Math.random() * valid.size()));
    }

    @Override
    public String getName() {
        return name;
    }
}
