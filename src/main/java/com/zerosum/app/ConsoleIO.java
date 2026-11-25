package com.zerosum.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

// The only class that reads the keyboard. One shared instance, so there is never a second reader on System.in.
public class ConsoleIO {

    // Message of the exception thrown at end of input; Main checks for it to leave cleanly.
    public static final String INPUT_CLOSED = "Input closed";

    // Deliberately never closed: closing it would close System.in for the whole app.
    private final BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

    public void println(String s) {
        System.out.println(s);
    }

    public void print(String s) {
        System.out.print(s);
        // print() has no newline, so flush to make the prompt appear before we wait for input.
        System.out.flush();
    }

    // When input is gone (EOF or I/O error), asking again would loop forever, so we fail loudly instead.
    public String readLine(String prompt) {
        print(prompt);
        String line;
        try {
            line = in.readLine();
        } catch (IOException e) {
            throw new IllegalStateException("Console cannot be read", e);
        }
        if (line == null) {
            throw new IllegalStateException(INPUT_CLOSED);
        }
        return line;
    }

    // Asks again until the user types a whole number in [min, max]. Bad input only shows a message, never crashes.
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt).trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                println("'" + line + "' is not a whole number. Please try again.");
            }
        }
    }

    public String readNonEmpty(String prompt) {
        while (true) {
            String line = readLine(prompt).trim();
            if (!line.isEmpty()) {
                return line;
            }
            println("This cannot be empty. Please try again.");
        }
    }
}
