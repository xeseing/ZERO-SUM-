package com.zerosum.exception;

public class InvalidMoveException extends Exception {
    public InvalidMoveException(String message) { // constructor (runs when board create exception)
        super(message); // passes message to parent
    }
}
