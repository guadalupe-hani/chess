package edu.austral.dissis.chess.exam;

import edu.austral.dissis.chess.engine.chess.ChessPieceType;
import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.variants.standard.StandardChess;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Played;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Rejected;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.test.TestBoard;
import edu.austral.dissis.chess.test.TestPiece;
import edu.austral.dissis.chess.test.TestPieceSymbols;
import edu.austral.dissis.chess.test.TestPosition;
import edu.austral.dissis.chess.test.TestSize;
import edu.austral.dissis.chess.test.game.BlackCheckMate;
import edu.austral.dissis.chess.test.game.FinalTestMoveResult;
import edu.austral.dissis.chess.test.game.TestGameRunner;
import edu.austral.dissis.chess.test.game.TestMoveFailure;
import edu.austral.dissis.chess.test.game.TestMoveResult;
import edu.austral.dissis.chess.test.game.TestMoveSuccess;
import edu.austral.dissis.chess.test.game.WhiteCheckMate;
import java.util.HashMap;
import java.util.Map;

public record ChessTestGameRunner(Game game) implements TestGameRunner {

  private static final int BOARD_SIZE = 8;

  public ChessTestGameRunner() {
    this(new StandardChess().newGame());
  }

  @Override
  public TestBoard getBoard() {
    return toTestBoard(game.board());
  }

  @Override
  public TestGameRunner withBoard(TestBoard testBoard) {
    return new ChessTestGameRunner(game.withBoard(toEngineBoard(testBoard)));
  }

  @Override
  public TestMoveResult executeMove(TestPosition from, TestPosition to) {
    Turn turn = new Turn(toEngine(from), toEngine(to), game.activeTeam());
    return switch (game.play(turn)) {
      case Rejected ignored -> new TestMoveFailure(getBoard());
      case Played played ->
          played
              .gameOver()
              .<TestMoveResult>map(this::toFinalResult)
              .orElseGet(() -> new TestMoveSuccess(this));
    };
  }

  @Override
  public TestMoveResult undo() {
    game.undo();
    return new TestMoveSuccess(this);
  }

  @Override
  public TestMoveResult redo() {
    game.redo();
    return new TestMoveSuccess(this);
  }

  // ───────────────────────── Traducción de vocabularios ─────────────────────────

  private FinalTestMoveResult toFinalResult(GameOver gameOver) {
    return gameOver.winner().equals(ChessTeams.WHITE)
        ? new WhiteCheckMate(getBoard())
        : new BlackCheckMate(getBoard());
  }

  private static Position toEngine(TestPosition position) {
    return new Position(position.getCol() - 1, BOARD_SIZE - position.getRow());
  }

  private static TestPosition toTest(Position position) {
    return new TestPosition(BOARD_SIZE - position.y(), position.x() + 1);
  }

  private static TestBoard toTestBoard(Board board) {
    Map<TestPosition, TestPiece> pieces = new HashMap<>();
    board.pieces().forEach((position, piece) -> pieces.put(toTest(position), toTestPiece(piece)));
    return new TestBoard(new TestSize(board.rows(), board.columns()), pieces);
  }

  private Board toEngineBoard(TestBoard testBoard) {
    Map<Position, Piece> pieces = new HashMap<>();
    Board reference = game.board();
    testBoard
        .getPieces()
        .forEach(
            (position, testPiece) ->
                pieces.put(toEngine(position), prototype(reference, testPiece)));
    return new Board(testBoard.getSize().getCols(), testBoard.getSize().getRows(), pieces);
  }


  private static Piece prototype(Board reference, TestPiece testPiece) {
    ChessPieceType type = toPieceType(testPiece.getPieceTypeSymbol());
    Team team =
        testPiece.getPlayerColorSymbol() == TestPieceSymbols.WHITE
            ? ChessTeams.WHITE
            : ChessTeams.BLACK;
    return reference.pieces().values().stream()
        .filter(piece -> piece.type() == type && piece.team().equals(team))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Sin prototipo para " + testPiece));
  }

  private static TestPiece toTestPiece(Piece piece) {
    char color =
        piece.team().equals(ChessTeams.WHITE) ? TestPieceSymbols.WHITE : TestPieceSymbols.BLACK;
    return new TestPiece(piece.type().symbol(), color);
  }

  private static ChessPieceType toPieceType(char symbol) {
    for (ChessPieceType type : ChessPieceType.values()) {
      if (type.symbol() == symbol) {
        return type;
      }
    }
    throw new IllegalArgumentException("Símbolo de pieza desconocido: " + symbol);
  }
}
