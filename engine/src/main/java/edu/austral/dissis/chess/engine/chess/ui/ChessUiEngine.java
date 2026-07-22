package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.chess.variants.ChessVariant;
import edu.austral.dissis.chess.engine.chess.variants.standard.StandardChess;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.Game;
import edu.austral.dissis.chess.engine.common.PieceType;
import edu.austral.dissis.chess.engine.common.Played;
import edu.austral.dissis.chess.engine.common.Rejected;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.gui.BoardSize;
import edu.austral.dissis.chess.gui.ChessPiece;
import edu.austral.dissis.chess.gui.GameInputEvent;
import edu.austral.dissis.chess.gui.GameState;
import edu.austral.dissis.chess.gui.Move;
import edu.austral.dissis.chess.gui.PlayerColor;
import edu.austral.dissis.chess.gui.Position;
import io.reactivex.rxjava3.core.Observable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class ChessUiEngine implements ChessUiController {
  private final Game game;
  private final PieceIdTracker pieceIds = new PieceIdTracker();

  public ChessUiEngine() {
    this(new StandardChess());
  }

  public ChessUiEngine(ChessVariant variant) {
    this.game = variant.newGame();
  }

  public Observable<GameState> process(Observable<GameInputEvent> inputs) {
    return inputs.map(this::handle);
  }

  private GameState handle(GameInputEvent event) {
    if (event instanceof GameInputEvent.MoveEvent moveEvent) {
      return applyMove(moveEvent.getMove());
    }
    if (event instanceof GameInputEvent.Undo) {
      game.undo();
    } else if (event instanceof GameInputEvent.Redo) {
      game.redo();
    }
    return playing();
  }

  private GameState applyMove(Move move) {
    if (move.getFrom().equals(move.getTo()) || !hasOwnPieceAt(move.getFrom())) {
      return playing();
    }
    Turn turn = new Turn(toEngine(move.getFrom()), toEngine(move.getTo()), game.activeTeam());
    return switch (game.play(turn)) {
      case Rejected rejected -> new GameState.InvalidMove(rejected.reason());
      case Played played ->
          played
              .gameOver()
              .<GameState>map(over -> new GameState.GameOver(toColor(over.winner())))
              .orElseGet(this::playing);
    };
  }

  private GameState playing() {
    Board board = game.board();
    return new GameState.Playing(
        new BoardSize(board.columns(), board.rows()),
        toChessPieces(board),
        toColor(game.activeTeam()),
        game.canUndo(),
        game.canRedo());
  }

  private List<ChessPiece> toChessPieces(Board board) {
    Map<edu.austral.dissis.chess.engine.common.Position, PieceIdTracker.PieceKey> keys =
        new java.util.HashMap<>();
    board
        .pieces()
        .forEach(
            (position, piece) ->
                keys.put(
                    position,
                    new PieceIdTracker.PieceKey(piece.team().name(), piece.type().name())));
    Map<edu.austral.dissis.chess.engine.common.Position, String> ids = pieceIds.assign(keys);

    List<ChessPiece> pieces = new ArrayList<>();
    board
        .pieces()
        .forEach(
            (position, piece) ->
                pieces.add(
                    new ChessPiece(
                        ids.get(position),
                        toColor(piece.team()),
                        toUi(position),
                        toPieceId(piece.type()))));
    return pieces;
  }

  public Set<Position> legalDestinations(Position from) {
    return game.legalDestinations(toEngine(from)).stream()
        .map(ChessUiEngine::toUi)
        .collect(Collectors.toUnmodifiableSet());
  }

  private boolean hasOwnPieceAt(Position position) {
    return game.board()
        .getPiece(toEngine(position))
        .filter(piece -> piece.team().equals(game.activeTeam()))
        .isPresent();
  }

  private static edu.austral.dissis.chess.engine.common.Position toEngine(Position position) {
    return new edu.austral.dissis.chess.engine.common.Position(
        position.getColumn() - 1, position.getRow() - 1);
  }

  private static Position toUi(edu.austral.dissis.chess.engine.common.Position position) {
    return new Position(position.y() + 1, position.x() + 1);
  }

  private static PlayerColor toColor(Team team) {
    return team.equals(ChessTeams.WHITE) ? PlayerColor.WHITE : PlayerColor.BLACK;
  }

  private static String toPieceId(PieceType type) {
    return type.name().toLowerCase(Locale.ROOT);
  }
}
