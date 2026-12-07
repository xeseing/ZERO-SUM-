package com.zerosum.db;

import com.zerosum.model.GameRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Writes finished games to the MySQL "games" table (see sql/schema.sql).
public class GameDao {

    // game_id and played_at are filled in by MySQL.
    private static final String INSERT =
            "INSERT INTO games (player1, player2, winner, result, total_moves) VALUES (?, ?, ?, ?, ?)";

    private final DBConnection db;

    public GameDao(DBConnection db) {
        this.db = db;
    }

    public void save(GameRecord game) throws SQLException {
        try (Connection c = db.open();
             PreparedStatement statement = c.prepareStatement(INSERT)) {
            statement.setString(1, game.getPlayer1());
            statement.setString(2, game.getPlayer2());
            statement.setString(3, game.getWinner()); // null for a draw, stored as NULL
            statement.setString(4, game.getResult());
            statement.setInt(5, game.getTotalMoves());
            statement.executeUpdate();
        }
    }
}
