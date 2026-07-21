package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.HashSet;
import java.util.Set;

public final class CheckersMovementRule implements MovementRule {
  private static final Set<Direction> DIAGONALS = Set.copyOf(Direction.DIAGONAL);

  private final Direction forward;
  private final boolean flyingKing;

  public CheckersMovementRule(Direction forward, boolean flyingKing) {
    this.forward = forward;
    this.flyingKing = flyingKing;
  }

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    return flyingKing ? kingDestinations(from, board, self) : manDestinations(from, board, self);
  }

  private Set<Position> manDestinations(Position from, Board board, Piece self) {
    Set<Position> result = new HashSet<>();
    for (Direction direction : DIAGONALS) {
      if (direction.dy() == forward.dy()) {
        addIfEmpty(result, direction.from(from), board);
      }
      Position enemy = direction.from(from);
      Position landing = direction.from(enemy);
      if (board.hasEnemyOf(enemy, self.team()) && board.isEmpty(landing)) {
        result.add(landing);
      }
    }
    return Set.copyOf(result);
  }

  private Set<Position> kingDestinations(Position from, Board board, Piece self) {
    Set<Position> result = new HashSet<>();
    for (Direction direction : DIAGONALS) {
      Position current = direction.from(from);
      while (board.isEmpty(current)) {
        result.add(current);
        current = direction.from(current);
      }
      if (board.hasEnemyOf(current, self.team())) {
        current = direction.from(current);
        while (board.isEmpty(current)) {
          result.add(current);
          current = direction.from(current);
        }
      }
    }
    return Set.copyOf(result);
  }

  private static void addIfEmpty(Set<Position> result, Position position, Board board) {
    if (board.isEmpty(position)) {
      result.add(position);
    }
  }
}
