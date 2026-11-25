CREATE DATABASE IF NOT EXISTS zerosum_ce3;
USE zerosum_ce3;

-- winner is NULL for a draw; result is one of P1_WIN, P2_WIN, DRAW.
CREATE TABLE IF NOT EXISTS games (
  game_id     INT AUTO_INCREMENT PRIMARY KEY,
  player1     VARCHAR(50) NOT NULL,
  player2     VARCHAR(50) NOT NULL,
  winner      VARCHAR(50) NULL,
  result      VARCHAR(10) NOT NULL,
  total_moves INT NOT NULL,
  played_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
