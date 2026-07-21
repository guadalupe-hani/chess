package edu.austral.dissis.chess.engine.common;

public interface MoveEffect {
  Board apply(Board board, Turn turn);

  default Board apply(Board before, Board after, Turn turn) {
    return apply(after, turn);
  }
}
