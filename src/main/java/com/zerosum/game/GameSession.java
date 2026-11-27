package com.zerosum.game;

import com.zerosum.exception.InvalidMoveException; // needed for exception 
import com.zerosum.player.Player; // The player type (human or bot). 

import java.util.function.Consumer; // functional interface  takes one value and returns nothing.



public class GameSession {

    private final Board board; // The board and the two players. final = set once.
    private final Player first; // player with X 
    private final Player second; // player with O
    

    private Consumer<Board> onMove = ignored -> { }; // A lambda that does nothing
    private int moveCount = 0;// count good moves 

    
    public GameSession(Board board, Player first, Player second) {
        this.board = board; // Stores the board and players. 
        this.first = first; // First player always plays X.
        this.second = second;
    }
    // to print to moves
    public void setOnMove(Consumer<Board> onMove) { // The menu can pass b -> System.out.println(b.render()).
        this.onMove = onMove; // Then each move prints the board except Practice games 
    }

    // Plays jab tak someone wins or  board is full.
    
    
    public Disc play() {// plays the whole game . Returns the winner's disc or Disc.EMPTY for a draw.
        Disc turn = Disc.X;// X always starts.
        while (true) {// game loop 
            
            makeMove(playerFor(turn), turn); // gets right player and makes one move 
            onMove.accept(board); // accept is the one method of Consumer 


            
            if (board.hasWon(turn)) { // Only the player who just moved can make a new line. 
                return turn;
            }
            if (board.isFull()) { // No space and no winner = draw.
                return Disc.EMPTY;
            }
            turn = turn.opponent(); // Change turn: X → O → X.
        }
    }

    private Player playerFor(Disc disc) { //  X → first player, O → second player.
        return disc == Disc.X ? first : second;
    }

    
    private void makeMove(Player player, Disc disc) { // Keeps asking until the move is legal.
        while (true) {
            int column = player.chooseMove(board, disc); // The same call works for a human or a bot. Java picks the right method at run time.
            try {
                board.drop(column, disc); // Try the move. If it works, count it and leave.
                moveCount++;
                return;
            } catch (InvalidMoveException e) {
                // The move was bad. The board did not change. The loop asks the same player again.
            }
        }
    }

    public int getMoveCount() { // Getter for the number of moves.
        return moveCount;
    }
}
