package edu.austral.dissis.chess.engine.checkers.pieces;

import edu.austral.dissis.chess.engine.checkers.CheckersMovementRule;
import edu.austral.dissis.chess.engine.checkers.CheckersPieceType;
import edu.austral.dissis.chess.engine.checkers.CheckersTeams;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import java.util.List;

public final class Man {
  private Man() {}

  public static Piece of(Team team) {
    return new Piece(
        CheckersPieceType.MAN,
        team,
        List.of(new CheckersMovementRule(forward(team), false)),
        false);
  }

  private static Direction forward(Team team) {
    return team.equals(CheckersTeams.WHITE) ? Direction.N : Direction.S;
  }
}
