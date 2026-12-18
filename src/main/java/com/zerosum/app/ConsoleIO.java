package com.zerosum.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class ConsoleIO {
    public static final String INPUT_CLOSED = "Input closed";

    private final BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

    public void println(String s) {
        System.out.println(s);
    }

    public void print(String s) {
        System.out.print(s);

        System.out.flush();
    }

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
