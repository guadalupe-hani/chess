package edu.austral.dissis.chess.engine.chess.variants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.pieces.King;
import edu.austral.dissis.chess.engine.chess.pieces.Pawn;
import edu.austral.dissis.chess.engine.chess.pieces.Rook;
import edu.austral.dissis.chess.engine.chess.ui.ChessUiEngine;
import edu.austral.dissis.chess.engine.chess.variants.capablanca.CapablancaChess;
import edu.austral.dissis.chess.engine.chess.variants.fischer.FischerChess;
import edu.austral.dissis.chess.engine.chess.variants.progressive.ProgressiveChess;
import edu.austral.dissis.chess.engine.chess.variants.standard.StandardChess;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Played;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.engine.common.movement.Direction;
import edu.austral.dissis.chess.gui.GameInputEvent;
import edu.austral.dissis.chess.gui.GameState;
import edu.austral.dissis.chess.gui.Move;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ChessVariantsTest {
  @Test
  void progressiveUsesTheTurnNumberAsTheMoveCount() {
    Game game = new ProgressiveChess().newGame();

    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(0, 6), new Position(0, 5), ChessTeams.WHITE)));
    assertEquals(ChessTeams.BLACK, game.activeTeam());

    game.play(new Turn(new Position(0, 1), new Position(0, 2), ChessTeams.BLACK));
    assertEquals(ChessTeams.BLACK, game.activeTeam());
    game.play(new Turn(new Position(1, 1), new Position(1, 2), ChessTeams.BLACK));
    assertEquals(ChessTeams.WHITE, game.activeTeam());
  }

  @Test
  void fischerHasOppositeColoredBishopsAndKingBetweenRooks() {
    Game game = new FischerChess(new Random(7)).newGame();
    Map<Integer, ChessPieceType> backRank = new HashMap<>();
    game.board()
        .pieces()
        .forEach(
            (position, piece) -> {
              if (position.y() == 0) {
                backRank.put(position.x(), (ChessPieceType) piece.type());
              }
            });

    int bishopA =
        backRank.entrySet().stream()
            .filter(entry -> entry.getValue() == ChessPieceType.BISHOP)
            .findFirst()
            .orElseThrow()
            .getKey();
    int bishopB =
        backRank.entrySet().stream()
            .filter(entry -> entry.getValue() == ChessPieceType.BISHOP)
            .skip(1)
            .findFirst()
            .orElseThrow()
            .getKey();
    int king =
        backRank.entrySet().stream()
            .filter(entry -> entry.getValue() == ChessPieceType.KING)
            .findFirst()
            .orElseThrow()
            .getKey();
    int rookA =
        backRank.entrySet().stream()
            .filter(entry -> entry.getValue() == ChessPieceType.ROOK)
            .findFirst()
            .orElseThrow()
            .getKey();
    int rookB =
        backRank.entrySet().stream()
            .filter(entry -> entry.getValue() == ChessPieceType.ROOK)
            .skip(1)
            .findFirst()
            .orElseThrow()
            .getKey();

    assertEquals(1, Math.abs(bishopA % 2 - bishopB % 2));
    assertTrue(rookA < king && king < rookB);
  }

  @Test
  void capablancaUsesTenFilesAndCompoundPieces() {
    Game game = new CapablancaChess().newGame();

    assertEquals(10, game.board().columns());
    assertEquals(8, game.board().rows());
    assertEquals(
        ChessPieceType.ARCHBISHOP, game.board().getPiece(new Position(2, 7)).orElseThrow().type());
    assertEquals(
        ChessPieceType.CHANCELLOR, game.board().getPiece(new Position(7, 7)).orElseThrow().type());
    assertTrue(game.legalDestinations(new Position(2, 7)).contains(new Position(3, 5)));
  }

  @Test
  void capablancaUiExposesMovesOnTheTenByEightBoard() {
    ChessUiEngine ui = new ChessUiEngine(new CapablancaChess());

    assertTrue(
        ui.legalDestinations(new edu.austral.dissis.chess.gui.Position(7, 1)).stream()
            .anyMatch(destination -> destination.getRow() == 6 && destination.getColumn() == 1));
  }

  @Test
  void capablancaMoveWorksThroughUserInterface() {
    ChessUiEngine ui = new ChessUiEngine(new CapablancaChess());

    GameState state =
        ui.process(
                io.reactivex.rxjava3.core.Observable.just(
                    new GameInputEvent.MoveEvent(
                        new Move(
                            new edu.austral.dissis.chess.gui.Position(7, 1),
                            new edu.austral.dissis.chess.gui.Position(6, 1)))))
            .blockingFirst();

    assertInstanceOf(GameState.Playing.class, state);
    assertTrue(
        ((GameState.Playing) state)
            .getPieces().stream()
                .anyMatch(
                    piece ->
                        piece.getPosition().getRow() == 6 && piece.getPosition().getColumn() == 1));
  }

  @Test
  void chess960CastlingFinishesOnStandardFiles() {
    Game game =
        customGame(
            new FischerChess(new Random(1)).newGame(),
            8,
            8,
            new Position(1, 7),
            King.of(ChessTeams.WHITE, CastlingConfiguration.standard()),
            new Position(0, 7),
            Rook.of(ChessTeams.WHITE),
            new Position(3, 7),
            Rook.of(ChessTeams.WHITE));

    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(1, 7), new Position(6, 7), ChessTeams.WHITE)));
    assertTrue(game.board().getPiece(new Position(5, 7)).isPresent());
    assertTrue(game.board().getPiece(new Position(6, 7)).isPresent());
  }

  @Test
  void capablancaCastlingMovesTheKingThreeSquares() {
    Game game =
        customGame(
            new CapablancaChess().newGame(),
            10,
            8,
            new Position(5, 7),
            King.of(ChessTeams.WHITE, CastlingConfiguration.capablanca()),
            new Position(0, 7),
            Rook.of(ChessTeams.WHITE),
            new Position(9, 7),
            Rook.of(ChessTeams.WHITE));

    assertInstanceOf(
        Played.class,
        game.play(new Turn(new Position(5, 7), new Position(8, 7), ChessTeams.WHITE)));
    assertTrue(game.board().getPiece(new Position(7, 7)).isPresent());
  }

  @Test
  void pawnsPromoteAutomaticallyToQueens() {
    Game game =
        customGame(
            new StandardChess().newGame(),
            8,
            8,
            new Position(0, 1),
            Pawn.of(ChessTeams.WHITE, Direction.N));

    game.play(new Turn(new Position(0, 1), new Position(0, 0), ChessTeams.WHITE));
    assertEquals(
        ChessPieceType.QUEEN, game.board().getPiece(new Position(0, 0)).orElseThrow().type());
  }

  @Test
  void capturingTheKingEndsTheGameInProgressive() {
    Game game =
        customGame(
            new ProgressiveChess().newGame(),
            8,
            8,
            new Position(0, 0),
            King.of(ChessTeams.WHITE, CastlingConfiguration.standard()),
            new Position(4, 4),
            Rook.of(ChessTeams.WHITE),
            new Position(4, 0),
            King.of(ChessTeams.BLACK, CastlingConfiguration.standard()));

    var result = game.play(new Turn(new Position(4, 4), new Position(4, 0), ChessTeams.WHITE));

    Played played = assertInstanceOf(Played.class, result);
    assertTrue(played.gameOver().isPresent(), "capturar el rey debe terminar la partida");
    assertEquals(ChessTeams.WHITE, played.gameOver().orElseThrow().winner());
  }

  private static Game customGame(Game template, int columns, int rows, Object... values) {
    Map<Position, Piece> pieces = new HashMap<>();
    for (int i = 0; i < values.length; i += 2) {
      pieces.put((Position) values[i], (Piece) values[i + 1]);
    }
    return template.withBoard(new Board(columns, rows, pieces));
  }
}
