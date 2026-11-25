package com.zerosum.game;

// three states of board cell X always moves first, so opponent() turns alternate.


public enum Disc {  // enum :-> class with fixed set of objects 
    EMPTY('.'), X('X'), O('O');  // 3 objects -> each passes char to constructor 



    
    private final char symbol;   //disc remembers its character

    Disc(char symbol) {     //enum constructor (private implicitly )
        this.symbol = symbol;  // this -> the field, 'symbol' = the parameter
    }

    public char getSymbol() {
        return symbol;
    }

    
    public Disc opponent() {    // used to switch turns
        
        
        if (this == X) {    // == -> correct for enums , only one object per value exists
            return O;
        }
        if (this == O) { //EMPTY has no opponent, returning EMPTY avoids an exception
            return X;
        }
        return EMPTY;
    }
}
