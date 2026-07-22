package edu.austral.dissis.chess.engine.chess.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import edu.austral.dissis.chess.engine.chess.ui.PieceIdTracker.PieceKey;
import edu.austral.dissis.chess.engine.common.Position;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * El contrato clave: cada pieza física conserva su id mientras exista, aunque cambie de posición o
 * (en promoción) de tipo.
 */
class PieceIdTrackerTest {

  private static final String W = "WHITE";
  private static final String B = "BLACK";

  private static Position at(int x, int y) {
    return new Position(x, y);
  }

  private static Map.Entry<Position, PieceKey> piece(int x, int y, String team, String type) {
    return Map.entry(at(x, y), new PieceKey(team, type));
  }

  @SafeVarargs
  private static Map<Position, PieceKey> board(Map.Entry<Position, PieceKey>... entries) {
    Map<Position, PieceKey> board = new HashMap<>();
    for (Map.Entry<Position, PieceKey> entry : entries) {
      board.put(entry.getKey(), entry.getValue());
    }
    return board;
  }

  @Test
  void keepsIdWhenPieceMoves() {
    PieceIdTracker tracker = new PieceIdTracker();

    Map<Position, String> before =
        tracker.assign(board(piece(4, 1, W, "PAWN"), piece(0, 0, W, "ROOK")));
    // El peón avanza 4,1 -> 4,3; la torre no se mueve.
    Map<Position, String> after =
        tracker.assign(board(piece(4, 3, W, "PAWN"), piece(0, 0, W, "ROOK")));

    assertEquals(
        before.get(at(4, 1)), after.get(at(4, 3)), "el peón que se movió debe conservar id");
    assertEquals(before.get(at(0, 0)), after.get(at(0, 0)), "la torre quieta conserva id");
  }

  @Test
  void keepsMoverIdOnCapture() {
    PieceIdTracker tracker = new PieceIdTracker();

    Map<Position, String> before =
        tracker.assign(board(piece(3, 3, W, "BISHOP"), piece(5, 5, B, "PAWN")));
    // El alfil captura al peón: 3,3 -> 5,5.
    Map<Position, String> after = tracker.assign(board(piece(5, 5, W, "BISHOP")));

    assertEquals(before.get(at(3, 3)), after.get(at(5, 5)), "el capturador conserva su id");
  }

  @Test
  void castlingKeepsKingAndRookSeparate() {
    PieceIdTracker tracker = new PieceIdTracker();

    Map<Position, String> before =
        tracker.assign(board(piece(4, 0, W, "KING"), piece(7, 0, W, "ROOK")));
    // Enroque corto: rey 4,0 -> 6,0 y torre 7,0 -> 5,0 en un mismo estado.
    Map<Position, String> after =
        tracker.assign(board(piece(6, 0, W, "KING"), piece(5, 0, W, "ROOK")));

    assertEquals(before.get(at(4, 0)), after.get(at(6, 0)), "el rey conserva su id");
    assertEquals(before.get(at(7, 0)), after.get(at(5, 0)), "la torre conserva su id");
    assertNotEquals(after.get(at(6, 0)), after.get(at(5, 0)), "rey y torre no deben compartir id");
  }

  @Test
  void promotionKeepsPawnId() {
    PieceIdTracker tracker = new PieceIdTracker();

    Map<Position, String> before = tracker.assign(board(piece(0, 6, W, "PAWN")));
    // El peón corona: 0,6 -> 0,7 y pasa a DAMA.
    Map<Position, String> after = tracker.assign(board(piece(0, 7, W, "QUEEN")));

    assertEquals(
        before.get(at(0, 6)), after.get(at(0, 7)), "la dama promovida hereda el id del peón");
  }
}
