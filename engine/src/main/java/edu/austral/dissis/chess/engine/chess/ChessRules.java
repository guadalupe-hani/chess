package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.chess.rules.CastlingEffect;
import edu.austral.dissis.chess.engine.chess.rules.CastlingPreconditions;
import edu.austral.dissis.chess.engine.chess.rules.PawnPromotionEffect;
import edu.austral.dissis.chess.engine.common.ExtinctionRule;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.WinCondition;
import java.util.List;

public final class ChessRules {

  private ChessRules() {}

  public static MoveRuleset standard() {
    return standard(CastlingConfiguration.standard());
  }

  public static MoveRuleset standard(CastlingConfiguration configuration) {
    return new MoveRuleset(
        List.of(new CastlingPreconditions(configuration)), // before
        List.of(new CastlingEffect(configuration), new PawnPromotionEffect()), // efectos
        List.of(new NoSelfCheck())); // after
  }


  public static List<WinCondition> standardWinConditions(MoveRuleset ruleset) {
    return List.of(new CheckmateRule(ruleset), new ExtinctionRule(ChessPieceType.KING));
  }
}
