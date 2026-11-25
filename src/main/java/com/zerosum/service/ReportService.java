package com.zerosum.service;

import com.zerosum.model.GameRecord;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Builds the stats lines from a list of games using Streams. No file or database inside, so ManualTestRunner can check it.
public class ReportService {

    // "Total games: N", then one line per result code, e.g. "DRAW: 3". TreeMap keeps the codes in alphabetical order.
    public List<String> summary(List<GameRecord> games) {
        List<String> lines = new ArrayList<>();
        lines.add("Total games: " + games.size());
        Map<String, Long> counts = games.stream()
                .collect(Collectors.groupingBy(GameRecord::getResult, TreeMap::new, Collectors.counting()));
        counts.forEach((result, count) -> lines.add(result + ": " + count));
        return lines;
    }

    // One line per player: best win rate first, then more wins, then name A-Z.
    // ponytail: the comparator recounts per comparison, O(n^2); fine for a few hundred games, precompute if it grows.
    public List<String> leaderboard(List<GameRecord> games) {
        Comparator<String> byName = Comparator.naturalOrder();
        Comparator<String> ranking = Comparator.comparingDouble((String name) -> winRate(name, games)).reversed()
                .thenComparing(Comparator.comparingLong((String name) -> winsOf(name, games)).reversed())
                .thenComparing(byName);
        return playerNames(games).stream()
                .sorted(ranking)
                .map(name -> leaderboardLine(name, games))
                .collect(Collectors.toList());
    }

    // Fraction 0..1 as a percentage with one decimal. Math.round + Double.toString always prints '.',
    // unlike String.format, which prints ',' on some locales and would break the tests.
    public static String percent(double fraction) {
        return Double.toString(Math.round(fraction * 1000) / 10.0);
    }

    // Everyone who appears as player 1 or player 2, each name once.
    private static List<String> playerNames(List<GameRecord> games) {
        List<String> names = new ArrayList<>();
        for (GameRecord game : games) {
            names.add(game.getPlayer1());
            names.add(game.getPlayer2());
        }
        return names.stream().distinct().collect(Collectors.toList());
    }

    private static long gamesOf(String name, List<GameRecord> games) {
        return games.stream()
                .filter(g -> name.equals(g.getPlayer1()) || name.equals(g.getPlayer2()))
                .count();
    }

    // equals() handles draws: the winner is null and never equals a name.
    private static long winsOf(String name, List<GameRecord> games) {
        return games.stream().filter(g -> name.equals(g.getWinner())).count();
    }

    // Never divides by zero: the name came from these games, so it played at least one.
    private static double winRate(String name, List<GameRecord> games) {
        return winsOf(name, games) / (double) gamesOf(name, games);
    }

    private static String leaderboardLine(String name, List<GameRecord> games) {
        return name + ": games " + gamesOf(name, games) + ", wins " + winsOf(name, games)
                + ", win rate " + percent(winRate(name, games)) + "%";
    }
}
