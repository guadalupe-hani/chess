package edu.austral.dissis.chess.engine.checkers.pieces;

import edu.austral.dissis.chess.engine.checkers.CheckersMovementRule;
import edu.austral.dissis.chess.engine.checkers.CheckersPieceType;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Team;
import java.util.List;

public final class King {
  private King() {}

  public static Piece of(Team team) {
    return new Piece(
        CheckersPieceType.KING, team, List.of(new CheckersMovementRule(null, true)), true);
  }
}
