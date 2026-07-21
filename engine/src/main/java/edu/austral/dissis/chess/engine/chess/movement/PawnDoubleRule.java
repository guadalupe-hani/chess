package edu.austral.dissis.chess.engine.chess.movement;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.Set;

public record PawnDoubleRule(Direction forward) implements MovementRule {

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    Position step = forward.from(from);
    Position target = forward.from(step);
    boolean allowed = !self.moved() && board.isEmpty(step) && board.isEmpty(target);
    return allowed ? Set.of(target) : Set.of();
  }

  @Override
  public Set<Position> attacks(Position from, Board board, Piece self) {
    return Set.of(); // el doble paso tampoco amenaza casillas
  }
}
