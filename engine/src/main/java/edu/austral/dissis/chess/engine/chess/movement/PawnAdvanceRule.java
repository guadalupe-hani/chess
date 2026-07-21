package edu.austral.dissis.chess.engine.chess.movement;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.Set;

public record PawnAdvanceRule(Direction forward) implements MovementRule {

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    Position target = forward.from(from);
    return board.isEmpty(target) ? Set.of(target) : Set.of();
  }

  @Override
  public Set<Position> attacks(Position from, Board board, Piece self) {
    return Set.of(); // avanzar de frente no amenaza ninguna casilla
  }
}
