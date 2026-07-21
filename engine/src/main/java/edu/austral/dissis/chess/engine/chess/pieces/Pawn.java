package edu.austral.dissis.chess.engine.chess.pieces;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.chess.movement.PawnAdvanceRule;
import edu.austral.dissis.chess.engine.chess.movement.PawnCaptureRule;
import edu.austral.dissis.chess.engine.chess.movement.PawnDoubleRule;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import java.util.List;

public final class Pawn {

  private Pawn() {}

  public static Piece of(Team team, Direction forward) {
    return new Piece(
        ChessPieceType.PAWN,
        team,
        List.of(
            new PawnAdvanceRule(forward),
            new PawnDoubleRule(forward),
            new PawnCaptureRule(forward)),
        false);
  }
}
