package edu.austral.dissis.chess.engine.checkers.ui;

import edu.austral.dissis.chess.engine.checkers.InternationalCheckers;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.Played;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Rejected;
import edu.austral.dissis.chess.engine.common.Turn;
import java.util.Set;

public final class CheckersUiEngine implements CheckersUiController {
  private final Game game = new InternationalCheckers().newGame();
  private GameOver gameOver;
  private String error;

  public CheckersUiState state() {
    return new CheckersUiState(
        game.board(),
        game.activeTeam(),
        game.canUndo(),
        game.canRedo(),
        java.util.Optional.ofNullable(gameOver),
        java.util.Optional.ofNullable(error));
  }

  public Set<Position> legalDestinations(Position from) {
    return game.legalDestinations(from);
  }

  public CheckersUiState move(Position from, Position to) {
    error = null;
    if (gameOver != null) {
      return state();
    }
    if (from.equals(to)
        || game.board()
            .getPiece(from)
            .filter(piece -> piece.team().equals(game.activeTeam()))
            .isEmpty()) {
      return state();
    }
    switch (game.play(new Turn(from, to, game.activeTeam()))) {
      case Rejected rejected -> error = rejected.reason();
      case Played played -> gameOver = played.gameOver().orElse(null);
    }
    return state();
  }

  public CheckersUiState undo() {
    game.undo();
    gameOver = null;
    error = null;
    return state();
  }

  public CheckersUiState redo() {
    game.redo();
    error = null;
    return state();
  }
}
