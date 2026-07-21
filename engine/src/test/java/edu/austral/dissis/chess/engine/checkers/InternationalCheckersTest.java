package edu.austral.dissis.chess.engine.checkers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.austral.dissis.chess.engine.checkers.pieces.King;
import edu.austral.dissis.chess.engine.checkers.pieces.Man;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Played;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Rejected;
import edu.austral.dissis.chess.engine.common.Turn;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InternationalCheckersTest {
  @Test
  void startsWithTwentyPiecesPerTeamOnTenByTenBoard() {
    Game game = new InternationalCheckers().newGame();

    assertEquals(10, game.board().columns());
    assertEquals(10, game.board().rows());
    assertEquals(20, count(game, CheckersTeams.WHITE));
    assertEquals(20, count(game, CheckersTeams.BLACK));
  }

  @Test
  void captureIsMandatory() {
    Game game = custom(whiteMan(1, 6), whiteMan(5, 6), blackMan(2, 5));

    assertInstanceOf(
        Rejected.class,
        game.play(new Turn(new Position(5, 6), new Position(4, 5), CheckersTeams.WHITE)));
    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(1, 6), new Position(3, 4), CheckersTeams.WHITE)));
  }

  @Test
  void onlyTheMaximumCaptureSequenceIsLegal() {
    Game game =
        custom(whiteMan(1, 6), whiteMan(5, 6), blackMan(2, 5), blackMan(4, 3), blackMan(6, 5));

    assertInstanceOf(
        Rejected.class,
        game.play(new Turn(new Position(5, 6), new Position(7, 4), CheckersTeams.WHITE)));
    assertTrue(game.legalDestinations(new Position(1, 6)).contains(new Position(3, 4)));
  }

  @Test
  void multipleCaptureKeepsTheTurnAndTheSamePiece() {
    Game game = custom(whiteMan(1, 6), blackMan(2, 5), blackMan(4, 3));

    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(1, 6), new Position(3, 4), CheckersTeams.WHITE)));
    assertEquals(CheckersTeams.WHITE, game.activeTeam());
    assertTrue(game.legalDestinations(new Position(3, 4)).contains(new Position(5, 2)));
    assertTrue(game.legalDestinations(new Position(1, 6)).isEmpty());

    Played result =
        assertInstanceOf(
            Played.class,
            game.play(new Turn(new Position(3, 4), new Position(5, 2), CheckersTeams.WHITE)));
    assertEquals(CheckersTeams.BLACK, game.activeTeam());
    assertEquals(CheckersTeams.WHITE, result.gameOver().map(GameOver::winner).orElseThrow());
  }

  @Test
  void manPromotesAtTheOppositeEdge() {
    Game game = custom(whiteMan(1, 1), blackMan(8, 8));

    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(1, 1), new Position(0, 0), CheckersTeams.WHITE)));
    assertEquals(
        CheckersPieceType.KING, game.board().getPiece(new Position(0, 0)).orElseThrow().type());
  }

  @Test
  void kingCanCaptureAndLandBeyondTheEnemy() {
    Game game = custom(king(1, 4), blackMan(3, 2));

    assertTrue(game.legalDestinations(new Position(1, 4)).contains(new Position(4, 1)));
    assertTrue(game.legalDestinations(new Position(1, 4)).contains(new Position(5, 0)));
    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(1, 4), new Position(5, 0), CheckersTeams.WHITE)));
  }

  private static Game custom(PiecePlacement... placements) {
    Map<Position, Piece> board = new HashMap<>();
    for (PiecePlacement placement : placements) {
      board.put(placement.position(), placement.piece());
    }
    return new InternationalCheckers().newGame().withBoard(new Board(10, 10, board));
  }

  private static int count(Game game, edu.austral.dissis.chess.engine.common.Team team) {
    return (int)
        game.board().pieces().values().stream().filter(piece -> piece.team().equals(team)).count();
  }

  private static PiecePlacement whiteMan(int x, int y) {
    return new PiecePlacement(new Position(x, y), Man.of(CheckersTeams.WHITE));
  }

  private static PiecePlacement blackMan(int x, int y) {
    return new PiecePlacement(new Position(x, y), Man.of(CheckersTeams.BLACK));
  }

  private static PiecePlacement king(int x, int y) {
    return new PiecePlacement(new Position(x, y), King.of(CheckersTeams.WHITE));
  }

  private record PiecePlacement(Position position, Piece piece) {}
}
