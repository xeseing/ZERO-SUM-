package com.zerosum.game;


public enum Disc {  // enum :-> class with fixed set of objects 
    EMPTY('.'), X('X'), O('O');  // 3 objects -> each passes char to constructor 
  


    
    private final char symbol;   //disc remembers its character

    Disc(char symbol) {     //enum constructor (private automatically ) , outside code cannot make a new Disc
        this.symbol = symbol;  // this -> the field, 'symbol' = the parameter  (Copies the paramater into field.)
    }




    public char getSymbol() { //GETTER : returns value of a private variable. (the character of this disc)
        return symbol; // (Board.render() uses it to print the grid.

  
    }

    
    public Disc opponent() {    // Gives the other player's disc. 
                                // GameSession uses it to change turns.
        
        
        if (this == X) {    
            return O;
        }
        if (this == O) { // if im 0 then opponent is X
            return X;
        }
        return EMPTY;  //EMPTY has no opponent. We return EMPTY and do not throw an error.
    }
}
