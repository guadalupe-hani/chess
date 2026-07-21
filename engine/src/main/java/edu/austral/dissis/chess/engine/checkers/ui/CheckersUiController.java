package edu.austral.dissis.chess.engine.checkers.ui;

import edu.austral.dissis.chess.engine.common.Position;
import java.util.Set;
import java.util.function.Consumer;

public interface CheckersUiController {
  CheckersUiState state();

  Set<Position> legalDestinations(Position from);

  CheckersUiState move(Position from, Position to);

  CheckersUiState undo();

  CheckersUiState redo();

  default void addStateListener(Consumer<CheckersUiState> listener) {}
}
