package com.zerosum.io;

import com.zerosum.model.GameRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Phase 1 storage: one text line per finished game, so games are kept without MySQL.
public class GameFileStore {

    public static final String DEFAULT_PATH = "data/games.txt";

    private final String path;
    // Corrupt lines found by the last loadAll(), so the menu can tell the user.
    private int skippedLines = 0;

    public GameFileStore(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    public int getSkippedLines() {
        return skippedLines;
    }

    // Appends (FileWriter append = true), so earlier games are never overwritten.
    public void save(GameRecord game) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, true))) {
            writer.write(game.toLine());
            writer.newLine();
        }
    }

    // Every game in file order. A missing file means no game was saved yet; a bad line is skipped, never fatal.
    public List<GameRecord> loadAll() throws IOException {
        List<GameRecord> games = new ArrayList<>();
        skippedLines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                addLine(games, line);
            }
        } catch (FileNotFoundException e) {
            // The first save creates the file, so an empty list is the right answer.
        }
        return games;
    }

    private void addLine(List<GameRecord> games, String line) {
        if (line.trim().isEmpty()) {
            return;
        }
        try {
            games.add(GameRecord.fromLine(line));
        } catch (IllegalArgumentException e) {
            skippedLines++;
        }
    }
}
