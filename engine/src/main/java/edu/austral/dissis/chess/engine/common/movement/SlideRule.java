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
    Position current = direction.from(from);
    while (board.isEmpty(current)) {
      reachable.add(current);
      current = direction.from(current);
    }
    if (board.hasEnemyOf(current, self.team())) {
      reachable.add(current);
    }
    return reachable;
  }
}
