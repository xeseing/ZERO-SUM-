package com.zerosum.game;

import com.zerosum.exception.InvalidMoveException;
import com.zerosum.player.Player;

import java.util.function.Consumer;

// Runs one game between two players on the board it is given. It never prints, so practice games run silently.
public class GameSession {

    private final Board board;
    private final Player first;
    private final Player second;
    // Called after every move. The default does nothing; the menu passes a lambda that prints the board.
    private Consumer<Board> onMove = ignored -> { };
    private int moveCount = 0;

    // The first player always plays X.
    public GameSession(Board board, Player first, Player second) {
        this.board = board;
        this.first = first;
        this.second = second;
    }

    public void setOnMove(Consumer<Board> onMove) {
        this.onMove = onMove;
    }

    // Plays until someone wins or the board is full. Returns the winner's disc, or Disc.EMPTY for a draw.
    public Disc play() {
        Disc turn = Disc.X;
        while (true) {
            makeMove(playerFor(turn), turn);
            onMove.accept(board);
            // Only the player who just moved can have completed a line.
            if (board.hasWon(turn)) {
                return turn;
            }
            if (board.isFull()) {
                return Disc.EMPTY;
            }
            turn = turn.opponent();
        }
    }

    private Player playerFor(Disc disc) {
        return disc == Disc.X ? first : second;
    }

    // Asks until the player picks a legal column. Bots always do; HumanPlayer checks before it returns.
    private void makeMove(Player player, Disc disc) {
        while (true) {
            int column = player.chooseMove(board, disc);
            try {
                board.drop(column, disc);
                moveCount++;
                return;
            } catch (InvalidMoveException e) {
                // The board is unchanged after an illegal choice, so simply ask the same player again.
            }
        }
    }

    public int getMoveCount() {
        return moveCount;
    }
}
