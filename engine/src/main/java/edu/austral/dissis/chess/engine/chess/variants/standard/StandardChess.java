package edu.austral.dissis.chess.engine.chess.variants.standard;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.chess.ChessRules;
import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.pieces.Bishop;
import edu.austral.dissis.chess.engine.chess.pieces.King;
import edu.austral.dissis.chess.engine.chess.pieces.Knight;
import edu.austral.dissis.chess.engine.chess.pieces.Queen;
import edu.austral.dissis.chess.engine.chess.pieces.Rook;
import edu.austral.dissis.chess.engine.chess.variants.ChessSetup;
import edu.austral.dissis.chess.engine.chess.variants.ChessVariant;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.StandardTurnPolicy;
import edu.austral.dissis.chess.engine.common.Team;
import java.util.List;
import java.util.function.Function;

// Standard 8x8
public final class StandardChess implements ChessVariant {
  private static final int SIZE = 8;
  private static final CastlingConfiguration CASTLING = CastlingConfiguration.standard();

  @Override
  public String id() {
    return "standard";
  }

  @Override
  public String displayName() {
    return "Chess";
  }

  @Override
  public Game newGame() {
    MoveRuleset ruleset = ChessRules.standard(CASTLING);
    return new Game(
        ChessSetup.initialBoard(SIZE, SIZE, backRank()),
        List.of(ChessTeams.WHITE, ChessTeams.BLACK),
        new StandardTurnPolicy(),
        ruleset,
        ChessRules.standardWinConditions(ruleset));
  }

  private List<Function<Team, edu.austral.dissis.chess.engine.common.Piece>> backRank() {
    return List.of(
        Rook::of,
        Knight::of,
        Bishop::of,
        Queen::of,
        team -> King.of(team, CASTLING),
        Bishop::of,
        Knight::of,
        Rook::of);
  }
}
