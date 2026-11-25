package com.zerosum.exception;    //which package the class lives 

public class InvalidMoveException extends Exception { //extends Exception = a CHECKED 

    public InvalidMoveException(String message) {   //constructor take the error text cuh 
    
        super(message);  //will pass text -> Exception
    // as to make the getMessage() works 
    }

}
