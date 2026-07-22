package edu.austral.dissis.chess.engine.common.movement;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import java.util.Set;

public interface MovementRule {

  //conjunto de casillas posibles
  Set<Position> destinations(Position from, Board board, Piece self);

  //lo que amenazo
  default Set<Position> attacks(Position from, Board board, Piece self) {
    return destinations(from, board, self);
  }
}
