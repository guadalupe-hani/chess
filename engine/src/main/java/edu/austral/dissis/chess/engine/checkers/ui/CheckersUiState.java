package edu.austral.dissis.chess.engine.checkers.ui;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.Team;
import java.util.Optional;

public record CheckersUiState(
    Board board,
    Team activeTeam,
    boolean canUndo,
    boolean canRedo,
    Optional<GameOver> gameOver,
    Optional<String> error) {
  public CheckersUiState {
    gameOver = gameOver.isEmpty() ? Optional.empty() : gameOver;
    error = error.isEmpty() ? Optional.empty() : error;
  }
}
