package com.zerosum.game;

public enum Disc {
    EMPTY('.'), X('X'), O('O');

    private final char symbol;

    Disc(char symbol) { // constructor (recieves character from enum)

        this.symbol = symbol;
    //  obj instance    const parameter
    }

    public char getSymbol() { // getter (method that returns a character)
        return symbol;
    }

    public Disc opponent() {
        if (this == X) { // checks current enum value
            return O;
        }
        if (this == O) {
            return X;
        }
        return EMPTY;
    }
}
