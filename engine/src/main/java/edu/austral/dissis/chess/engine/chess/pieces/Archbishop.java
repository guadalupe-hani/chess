package edu.austral.dissis.chess.engine.chess.pieces;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.PieceRules;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.ArrayList;
import java.util.List;

public final class Archbishop {
  private Archbishop() {}

  public static Piece of(Team team) {
    List<MovementRule> rules = new ArrayList<>(PieceRules.slides(Direction.DIAGONAL));
    rules.addAll(PieceRules.leaps(Knight.LEAPS));
    return new Piece(ChessPieceType.ARCHBISHOP, team, rules, false);
  }
}
