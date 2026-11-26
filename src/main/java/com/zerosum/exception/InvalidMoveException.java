package com.zerosum.exception; 

public class InvalidMoveException extends Exception { //new class that inherits from Exception (checked exception) 

    public InvalidMoveException(String message) {   //constructor take the error text cuh 
    
        super(message);  // text to Exception constructor. 
    // e.getMessage() will return this text.          
    }

}
