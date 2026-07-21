package edu.austral.dissis.chess.engine.chess.variants;

import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.pieces.Pawn;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class ChessSetup {
  private ChessSetup() {}

  public static Board initialBoard(int columns, int rows, List<Function<Team, Piece>> backRank) {
    Map<Position, Piece> pieces = new HashMap<>();
    placeArmy(pieces, ChessTeams.WHITE, Direction.N, rows - 1, rows - 2, backRank);
    placeArmy(pieces, ChessTeams.BLACK, Direction.S, 0, 1, backRank);
    return new Board(columns, rows, pieces);
  }

  private static void placeArmy(
      Map<Position, Piece> board,
      Team team,
      Direction forward,
      int backRow,
      int pawnRow,
      List<Function<Team, Piece>> backRank) {
    for (int x = 0; x < backRank.size(); x++) {
      board.put(new Position(x, backRow), backRank.get(x).apply(team));
      board.put(new Position(x, pawnRow), Pawn.of(team, forward));
    }
  }
}
