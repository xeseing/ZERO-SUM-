package com.zerosum.service;

import com.zerosum.model.GameRecord;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ReportService {
    public List<String> summary(List<GameRecord> games) {
        List<String> lines = new ArrayList<>();
        lines.add("Total games: " + games.size());
        Map<String, Long> counts = games.stream()
                .collect(Collectors.groupingBy(GameRecord::getResult, TreeMap::new, Collectors.counting()));
        counts.forEach((result, count) -> lines.add(result + ": " + count));
        return lines;
    }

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

    public static String percent(double fraction) {
        return Double.toString(Math.round(fraction * 1000) / 10.0);
    }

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

    private static long winsOf(String name, List<GameRecord> games) {
        return games.stream().filter(g -> name.equals(g.getWinner())).count();
    }

    private static double winRate(String name, List<GameRecord> games) {
        return winsOf(name, games) / (double) gamesOf(name, games);
    }

    private static String leaderboardLine(String name, List<GameRecord> games) {
        return name + ": games " + gamesOf(name, games) + ", wins " + winsOf(name, games)
                + ", win rate " + percent(winRate(name, games)) + "%";
    }
}
