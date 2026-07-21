package edu.austral.dissis.chess.engine.chess.variants.progressive;

import edu.austral.dissis.chess.engine.chess.ChessRules;
import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.variants.ChessVariant;
import edu.austral.dissis.chess.engine.chess.variants.standard.StandardChess;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.ProgressiveTurnPolicy;
import java.util.List;

public final class ProgressiveChess implements ChessVariant {
  @Override
  public String id() {
    return "progressive";
  }

  @Override
  public String displayName() {
    return "Progressive Chess";
  }

  @Override
  public Game newGame() {
    StandardChess standard = new StandardChess();
    MoveRuleset ruleset = ChessRules.standard();
    return new Game(
        standard.newGame().board(),
        List.of(ChessTeams.WHITE, ChessTeams.BLACK),
        new ProgressiveTurnPolicy(),
        ruleset,
        ChessRules.standardWinConditions(ruleset));
  }
}
