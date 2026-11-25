package com.zerosum.player;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;

// What GameSession needs from anyone who plays, so humans and bots are interchangeable (polymorphism).
public interface Player {

    // Returns a 1-based column. "me" is the disc this player is playing this game.
    int chooseMove(Board board, Disc me);

    String getName();
}
