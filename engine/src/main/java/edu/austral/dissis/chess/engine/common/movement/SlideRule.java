package edu.austral.dissis.chess.engine.common.movement;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import java.util.HashSet;
import java.util.Set;

// desliza en una dirección hasta el borde o hasta la que puede comer
public record SlideRule(Direction direction) implements MovementRule {

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    Set<Position> reachable = new HashSet<>();
    Position current = direction.from(from); //primera casilla en esa direcc
    //camina en esa direcc hasta que encuentra algo
    while (board.isEmpty(current)) {
      reachable.add(current); //agrego como destino valido
      current = direction.from(current); //avanzo un paso
    }
    if (board.hasEnemyOf(current, self.team())) {
      reachable.add(current); //la agrego
    }
    return reachable;
  }
}
