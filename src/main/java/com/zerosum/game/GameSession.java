package com.zerosum.game;

import com.zerosum.exception.InvalidMoveException;
import com.zerosum.player.Player;

import java.util.function.Consumer;

public class GameSession {
    private final Board board;
    private final Player first;
    private final Player second;

    private Consumer<Board> onMove = ignored -> { }; // lambda function that takes a Board does nothing
    private int moveCount = 0;


    // setup match bw 2 players
    public GameSession(Board board, Player first, Player second) { // constructor
        this.board = board;
        this.first = first;
        this.second = second;
    }


    public void setOnMove(Consumer<Board> onMove) { // setter
        this.onMove = onMove;
    }


    // play the match (until someone wins)
    public Disc play() {
        Disc turn = Disc.X;
        while (true) {
            makeMove(playerFor(turn), turn);
            onMove.accept(board);

            if (board.hasWon(turn)) { // who just won
                return turn;
            }
            if (board.isFull()) { // draw
                return Disc.EMPTY;
            }
            turn = turn.opponent(); // switch turns
        }
    }

    private Player playerFor(Disc disc) { // give object of player who's playing now
        return disc == Disc.X ? first : second;
    }

    private void makeMove(Player player, Disc disc) {
        while (true) {
            int column = player.chooseMove(board, disc); // ask player to choose a column
            try {
                board.drop(column, disc);
                moveCount++;
                return;
            } catch (InvalidMoveException e) {
            }
        }
    }

    public int getMoveCount() { // no. of moves
        return moveCount;
    }
}
