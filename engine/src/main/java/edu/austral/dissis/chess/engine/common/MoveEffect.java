package edu.austral.dissis.chess.engine.common;

//despues del mov base
public interface MoveEffect {
  Board apply(Board board, Turn turn); //nuevo tablero con efecto aplicado

  //contexto extra, ej castling effect (tablero before)
  default Board apply(Board before, Board after, Turn turn) {
    return apply(after, turn);
  }
}
