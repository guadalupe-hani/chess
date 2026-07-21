package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.common.Attacks;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import java.util.Map;
import java.util.Optional;

public final class ChessAttacks {

  private ChessAttacks() {}

  public static boolean isInCheck(Board board, Team team) {
    return kingPosition(board, team)
        .map(king -> Attacks.isAttackedByEnemy(board, king, team))
        .orElse(false);
  }

  public static Optional<Position> kingPosition(Board board, Team team) {
    return board.pieces().entrySet().stream()
        .filter(entry -> entry.getValue().team().equals(team))
        .filter(entry -> entry.getValue().type() == ChessPieceType.KING)
        .map(Map.Entry::getKey)
        .findFirst();
  }
}
