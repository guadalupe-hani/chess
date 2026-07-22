package edu.austral.dissis.chess.engine.common;

import java.util.Optional;

//misma para before y after
public interface MoveValidation {
  Optional<String> validate(Board board, Turn turn);

  //ej mandatory maximum capture
  default Optional<String> validate(GameState state, Board board, Turn turn) {
    return validate(board, turn);
  }
}
