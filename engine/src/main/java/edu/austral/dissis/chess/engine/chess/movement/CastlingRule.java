package edu.austral.dissis.chess.engine.chess.movement;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public record CastlingRule(CastlingConfiguration configuration) implements MovementRule {
  public CastlingRule() {
    this(CastlingConfiguration.standard());
  }

  @Override
  public Set<Position> destinations(Position from, Board board, Piece self) {
    if (self.moved() || self.type() != ChessPieceType.KING) {
      return Set.of();
    }
    Set<Position> targets = new HashSet<>();
    addCastle(targets, from, board, self, true);
    addCastle(targets, from, board, self, false);
    return Set.copyOf(targets);
  }

  @Override
  public Set<Position> attacks(Position from, Board board, Piece self) {
    return Set.of();
  }

  private void addCastle(
      Set<Position> targets, Position king, Board board, Piece self, boolean kingSide) {
    Position finalKing = configuration.finalKingPosition(king, kingSide);
    Optional<Position> rook = configuration.rookPosition(board, king, self.team(), kingSide);
    if (rook.isPresent() && canCastle(board, king, finalKing, rook.get())) {
      targets.add(finalKing);
    }
  }

  private boolean canCastle(Board board, Position king, Position finalKing, Position rook) {
    Position finalRook =
        configuration.finalRookPosition(king, configuration.kingSide(king, finalKing));
    return between(king, finalKing).stream()
            .allMatch(position -> isVacantOrOriginal(board, position, king, rook))
        && between(rook, finalRook).stream()
            .allMatch(position -> isVacantOrOriginal(board, position, king, rook))
        && isVacantOrOriginal(board, finalKing, king, rook)
        && isVacantOrOriginal(board, finalRook, king, rook);
  }

  private boolean isVacantOrOriginal(Board board, Position position, Position king, Position rook) {
    return board.isEmpty(position) || position.equals(king) || position.equals(rook);
  }

  private static Set<Position> between(Position from, Position to) {
    Set<Position> positions = new HashSet<>();
    int dx = Integer.signum(to.x() - from.x());
    int dy = Integer.signum(to.y() - from.y());
    Position current = from.add(dx, dy);
    while (!current.equals(to)) {
      positions.add(current);
      current = current.add(dx, dy);
    }
    return positions;
  }
}
