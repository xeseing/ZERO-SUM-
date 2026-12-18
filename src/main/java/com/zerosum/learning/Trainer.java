package com.zerosum.learning;

import com.zerosum.game.Board;
import com.zerosum.game.Disc;
import com.zerosum.game.GameSession;
import com.zerosum.player.LearningBot;
import com.zerosum.player.Player;
import com.zerosum.player.RandomBot;

public class Trainer {
    private static final double PRACTICE_EPSILON = 0.2;

    private final QTable table;

    public Trainer(QTable table) {
        this.table = table;
    }

    public int practice(int games) {
        if (games < 1) {
            throw new IllegalArgumentException("games must be at least 1");
        }
        for (int i = 0; i < games; i++) {
            LearningBot bot = newBot(PRACTICE_EPSILON);
            bot.learn(playGame(bot, i % 2 == 0));
        }
        return games;
    }

    public double evaluate(int games) {
        if (games < 1) {
            throw new IllegalArgumentException("games must be at least 1");
        }
        int wins = 0;
        for (int i = 0; i < games; i++) {
            LearningBot bot = newBot(0.0);
            double result = playGame(bot, i % 2 == 0);
            bot.forget();
            if (result > 0) {
                wins++;
            }
        }
        return wins / (double) games;
    }

    private LearningBot newBot(double epsilon) {
        LearningBot bot = new LearningBot("LearningBot", table);
        bot.setEpsilon(epsilon);
        return bot;
    }

    private double playGame(LearningBot bot, boolean botFirst) {
        Player opponent = new RandomBot("RandomBot");
        Board board = new Board(Board.DEFAULT_ROWS, Board.DEFAULT_COLS, Board.DEFAULT_WIN_LENGTH);
        GameSession session = botFirst
                ? new GameSession(board, bot, opponent)
                : new GameSession(board, opponent, bot);
        Disc winner = session.play();
        Disc botDisc = botFirst ? Disc.X : Disc.O;
        if (winner == Disc.EMPTY) {
            return 0.0;
        }
        return winner == botDisc ? 1.0 : -1.0;
    }
}
