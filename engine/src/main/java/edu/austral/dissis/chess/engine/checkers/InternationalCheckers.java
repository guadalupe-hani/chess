package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.checkers.pieces.Man;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.PieceExtinctionRule;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class InternationalCheckers {
  private static final int SIZE = 10;

  public Game newGame() {
    MoveRuleset ruleset = CheckersRules.international();
    return new Game(
        initialBoard(),
        List.of(CheckersTeams.WHITE, CheckersTeams.BLACK),
        new CheckersTurnPolicy(),
        ruleset,
        List.of(new PieceExtinctionRule(), new CheckersNoMovesRule(ruleset)));
  }

  private Board initialBoard() {
    Map<Position, Piece> pieces = new HashMap<>();
    placeRows(pieces, CheckersTeams.BLACK, 0, 4);
    placeRows(pieces, CheckersTeams.WHITE, 6, 10);
    return new Board(SIZE, SIZE, pieces);
  }

  private void placeRows(Map<Position, Piece> pieces, Team team, int fromRow, int toRow) {
    for (int y = fromRow; y < toRow; y++) {
      for (int x = 0; x < SIZE; x++) {
        if ((x + y) % 2 == 1) {
          pieces.put(new Position(x, y), Man.of(team));
        }
      }
    }
  }
}
