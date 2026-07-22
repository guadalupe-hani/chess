package edu.austral.dissis.chess.engine.common.movement;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import java.util.Set;

// salta a una casilla fija (ignora lo que haya en el medio, ej caballo y rey)
public record LeapRule(Direction offset) implements MovementRule {

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    Position target = offset.from(from);
    boolean landable = board.isEmpty(target) || board.hasEnemyOf(target, self.team());
    //si puedo ocupar esa casilla, devuelvo un conj con esa casilla y sino uno vacio
    return landable ? Set.of(target) : Set.of(); //solo una casilla
  }
}
