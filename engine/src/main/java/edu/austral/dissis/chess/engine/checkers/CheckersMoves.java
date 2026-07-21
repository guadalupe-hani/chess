package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

final class CheckersMoves {
  private static final Set<Direction> DIAGONALS = Set.copyOf(Direction.DIAGONAL);

  private CheckersMoves() {}

  static boolean isCapture(Board board, Turn turn) {
    return capturedPosition(board, turn).isPresent();
  }

  static Optional<Position> capturedPosition(Board board, Turn turn) {
    int dx = turn.end().x() - turn.start().x();
    int dy = turn.end().y() - turn.start().y();
    if (dx == 0 || Math.abs(dx) != Math.abs(dy)) {
      return Optional.empty();
    }
    Direction direction = new Direction(Integer.signum(dx), Integer.signum(dy));
    Position current = direction.from(turn.start());
    Position enemy = null;
    while (!current.equals(turn.end())) {
      if (board.getPiece(current).isPresent()) {
        if (enemy != null || !board.hasEnemyOf(current, turn.team())) {
          return Optional.empty();
        }
        enemy = current;
      }
      current = direction.from(current);
    }
    return Optional.ofNullable(enemy);
  }

  static Set<Position> captureDestinations(Position from, Board board, Piece piece) {
    Set<Position> captures = new HashSet<>();
    for (Position to : piece.legalDestinations(from, board)) {
      if (isCapture(board, new Turn(from, to, piece.team()))) {
        captures.add(to);
      }
    }
    return Set.copyOf(captures);
  }

  static int maxCaptures(Board board, Team team) {
    return board.pieces().entrySet().stream()
        .filter(entry -> entry.getValue().team().equals(team))
        .mapToInt(entry -> maxCapturesFrom(board, entry.getKey(), entry.getValue()))
        .max()
        .orElse(0);
  }

  static int maxCapturesFrom(Board board, Position from, Piece piece) {
    int best = 0;
    for (Position to : captureDestinations(from, board, piece)) {
      Board after = applyCapture(board, from, to, piece);
      boolean promoted =
          piece.type() == CheckersPieceType.MAN && isPromotionRow(to, piece.team(), board.rows());
      int continuation =
          promoted ? 0 : maxCapturesFrom(after, to, after.getPiece(to).orElseThrow());
      best = Math.max(best, 1 + continuation);
    }
    return best;
  }

  static Board applyCapture(Board board, Position from, Position to, Piece piece) {
    Position captured = capturedPosition(board, new Turn(from, to, piece.team())).orElseThrow();
    return board.withoutPieceAt(from).withoutPieceAt(captured).withPieceAt(to, piece.markMoved());
  }

  static boolean isPromotionRow(Position position, Team team, int rows) {
    return team.equals(CheckersTeams.WHITE) ? position.y() == 0 : position.y() == rows - 1;
  }
}
