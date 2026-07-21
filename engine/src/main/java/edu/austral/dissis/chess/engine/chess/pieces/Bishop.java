package edu.austral.dissis.chess.engine.chess.pieces;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.PieceRules;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;

public final class Bishop {

  private Bishop() {}

  public static Piece of(Team team) {
    return new Piece(ChessPieceType.BISHOP, team, PieceRules.slides(Direction.DIAGONAL), false);
  }
}
