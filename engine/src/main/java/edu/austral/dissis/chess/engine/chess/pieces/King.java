package edu.austral.dissis.chess.engine.chess.pieces;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.chess.movement.CastlingRule;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.PieceRules;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.engine.common.movement.MovementRule;
import java.util.ArrayList;
import java.util.List;

public final class King {

  private King() {}

  public static Piece of(Team team) {
    return of(team, CastlingConfiguration.standard());
  }

  public static Piece of(Team team, CastlingConfiguration configuration) {
    List<MovementRule> rules = new ArrayList<>(PieceRules.leaps(Direction.ALL));
    rules.add(new CastlingRule(configuration));
    return new Piece(ChessPieceType.KING, team, rules, false);
  }
}
