package edu.austral.dissis.chess.engine.chess.pieces;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.PieceRules;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.ArrayList;
import java.util.List;

public final class Chancellor {
  private Chancellor() {}

  public static Piece of(Team team) {
    List<MovementRule> rules = new ArrayList<>(PieceRules.slides(Direction.ORTHOGONAL));
    rules.addAll(PieceRules.leaps(Knight.LEAPS));
    return new Piece(ChessPieceType.CHANCELLOR, team, rules, false);
  }
}
