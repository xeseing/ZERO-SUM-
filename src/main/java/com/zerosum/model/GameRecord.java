package com.zerosum.model;

// One finished game as a plain object, so the file store, the reports and the tests share one shape.
public class GameRecord {

    public static final String P1_WIN = "P1_WIN";
    public static final String P2_WIN = "P2_WIN";
    public static final String DRAW = "DRAW";

    // Field separator in data/games.txt. Main replaces ';' in names, so it never appears inside a field.
    private static final String SEPARATOR = ";";
    private static final int FIELD_COUNT = 6;

    private final String player1;
    private final String player2;
    // Name of the winner, or null for a draw.
    private final String winner;
    private final String result;
    private final int totalMoves;
    // Text from LocalDateTime, or null if unknown.
    private final String playedAt;

    public GameRecord(String player1, String player2, String winner,
                      String result, int totalMoves, String playedAt) {
        this.player1 = player1;
        this.player2 = player2;
        this.winner = winner;
        this.result = result;
        this.totalMoves = totalMoves;
        this.playedAt = playedAt;
    }

    public String getPlayer1() {
        return player1;
    }

    public String getPlayer2() {
        return player2;
    }

    public String getWinner() {
        return winner;
    }

    public String getResult() {
        return result;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public String getPlayedAt() {
        return playedAt;
    }

    // player1;player2;winner;result;totalMoves;playedAt. A null field is written as empty (names are never empty).
    public String toLine() {
        return String.join(SEPARATOR, player1, player2, emptyIfNull(winner), result,
                String.valueOf(totalMoves), emptyIfNull(playedAt));
    }

    // The reverse of toLine(). Throws IllegalArgumentException so the file store can skip a corrupt line.
    public static GameRecord fromLine(String line) {
        // -1 keeps empty fields at the end (a draw with no date ends with ";;").
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Expected " + FIELD_COUNT + " fields separated by ';' but found "
                    + parts.length + ": " + line);
        }
        String result = parts[3];
        if (!P1_WIN.equals(result) && !P2_WIN.equals(result) && !DRAW.equals(result)) {
            throw new IllegalArgumentException("Unknown result '" + result + "' in line: " + line);
        }
        int totalMoves;
        try {
            totalMoves = Integer.parseInt(parts[4]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Total moves is not a whole number: '" + parts[4] + "' in line: " + line);
        }
        return new GameRecord(parts[0], parts[1], nullIfEmpty(parts[2]), result, totalMoves, nullIfEmpty(parts[5]));
    }

    private static String emptyIfNull(String value) {
        return value == null ? "" : value;
    }

    private static String nullIfEmpty(String value) {
        return value.isEmpty() ? null : value;
    }

    @Override
    public String toString() {
        String winnerText = winner == null ? "none" : winner;
        return player1 + " vs " + player2 + ": " + result + ", winner " + winnerText + ", "
                + totalMoves + " moves" + (playedAt == null ? "" : ", " + playedAt);
    }
}
