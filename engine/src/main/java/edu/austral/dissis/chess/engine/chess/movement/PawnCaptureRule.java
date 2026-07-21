package edu.austral.dissis.chess.engine.chess.movement;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record PawnCaptureRule(Direction forward) implements MovementRule {

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    Set<Position> captures = new HashSet<>();
    for (Position diagonal : diagonals(from)) {
      if (board.hasEnemyOf(diagonal, self.team())) {
        captures.add(diagonal);
      }
    }
    return captures;
  }

  @Override
  public Set<Position> attacks(Position from, Board board, Piece self) {
    return diagonals(from).stream().filter(board::isInside).collect(Collectors.toSet());
  }

  private List<Position> diagonals(Position from) {
    return List.of(from.add(1, forward.dy()), from.add(-1, forward.dy()));
  }
}
