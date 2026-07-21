package edu.austral.dissis.chess.engine.chess.pieces;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.PieceRules;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import java.util.List;

public final class Knight {

  static final List<Direction> LEAPS =
      List.of(
          new Direction(1, 2), new Direction(2, 1),
          new Direction(-1, 2), new Direction(-2, 1),
          new Direction(1, -2), new Direction(2, -1),
          new Direction(-1, -2), new Direction(-2, -1));

  private Knight() {}

  public static Piece of(Team team) {
    return new Piece(ChessPieceType.KNIGHT, team, PieceRules.leaps(LEAPS), false);
  }
}
