package edu.austral.dissis.chess.engine.common;

import java.util.Optional;

public interface MoveValidation {
  Optional<String> validate(Board board, Turn turn);

  default Optional<String> validate(GameState state, Board board, Turn turn) {
    return validate(board, turn);
  }
}
