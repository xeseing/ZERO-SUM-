package com.zerosum.player;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;

public interface Player {
    int chooseMove(Board board, Disc me);

    String getName();
}
