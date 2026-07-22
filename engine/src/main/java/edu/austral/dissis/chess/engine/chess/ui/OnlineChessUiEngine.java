package edu.austral.dissis.chess.engine.chess.ui;

import edu.austral.dissis.chess.engine.chess.ChessTeams;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.multiplayer.GameSnapshot;
import edu.austral.dissis.chess.engine.multiplayer.MoveRejectedMessage;
import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.ProtocolErrorMessage;
import edu.austral.dissis.chess.engine.multiplayer.RoleAssignedMessage;
import edu.austral.dissis.chess.gui.BoardSize;
import edu.austral.dissis.chess.gui.ChessPiece;
import edu.austral.dissis.chess.gui.GameInputEvent;
import edu.austral.dissis.chess.gui.GameState;
import edu.austral.dissis.chess.gui.Move;
import edu.austral.dissis.chess.gui.PlayerColor;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class OnlineChessUiEngine implements ChessUiController, OnlineClient.Listener {
  private final OnlineClient client;
  private final PieceIdTracker pieceIds = new PieceIdTracker();
  private final BehaviorSubject<GameState> states = BehaviorSubject.create();
  private volatile edu.austral.dissis.chess.engine.multiplayer.PlayerRole role =
      edu.austral.dissis.chess.engine.multiplayer.PlayerRole.SPECTATOR;
  private volatile GameSnapshot snapshot;

  public OnlineChessUiEngine(OnlineClient client) {
    this.client = client;
    client.setListener(this);
  }

  @Override
  public Observable<GameState> process(Observable<GameInputEvent> inputs) {
    inputs.subscribe(this::handle);
    return states;
  }

  @Override
  public Set<edu.austral.dissis.chess.gui.Position> legalDestinations(
      edu.austral.dissis.chess.gui.Position from) {
    GameSnapshot current = snapshot;
    if (current == null
        || role == edu.austral.dissis.chess.engine.multiplayer.PlayerRole.SPECTATOR) {
      return Set.of();
    }
    if (!role.controlsTeam(current.activeTeam())) {
      return Set.of();
    }
    Position engineFrom = toEngine(from);
    boolean ownPiece =
        current.pieces().stream()
            .anyMatch(
                piece ->
                    piece.x() == engineFrom.x()
                        && piece.y() == engineFrom.y()
                        && role.controlsTeam(piece.team()));
    if (!ownPiece) {
      return Set.of();
    }
    return current.legalMoves().stream()
        .filter(move -> move.fromX() == engineFrom.x() && move.fromY() == engineFrom.y())
        .map(move -> new edu.austral.dissis.chess.gui.Position(move.toY() + 1, move.toX() + 1))
        .collect(Collectors.toUnmodifiableSet());
  }

  private void handle(GameInputEvent event) {
    if (event instanceof GameInputEvent.MoveEvent moveEvent) {
      Move move = moveEvent.getMove();
      try {
        client.sendMove(toEngine(move.getFrom()), toEngine(move.getTo()));
      } catch (IOException exception) {
        states.onNext(new GameState.InvalidMove(exception.getMessage()));
      }
    } else if (!(event instanceof GameInputEvent.Init)) {
      GameState current = currentState();
      if (current != null) {
        states.onNext(current);
      }
    }
  }

  @Override
  public void onRoleAssigned(RoleAssignedMessage message) {
    role = message.role();
  }

  @Override
  public void onState(GameSnapshot next) {
    snapshot = next;
    states.onNext(toGameState(next, next.error()));
  }

  @Override
  public void onRejected(MoveRejectedMessage message) {
    GameState current = currentState();
    states.onNext(new GameState.InvalidMove(message.reason()));
    if (current != null) {
      states.onNext(current);
    }
  }

  @Override
  public void onProtocolError(ProtocolErrorMessage message) {
    states.onNext(new GameState.InvalidMove(message.reason()));
  }

  @Override
  public void onDisconnected(IOException exception) {
    states.onNext(new GameState.InvalidMove("Conexión perdida: " + exception.getMessage()));
  }

  private GameState currentState() {
    GameSnapshot current = snapshot;
    return current == null ? null : toGameState(current, current.error());
  }

  private GameState toGameState(GameSnapshot snapshot, String error) {
    java.util.Map<Position, PieceIdTracker.PieceKey> keys = new java.util.HashMap<>();
    snapshot
        .pieces()
        .forEach(
            piece ->
                keys.put(
                    new Position(piece.x(), piece.y()),
                    new PieceIdTracker.PieceKey(piece.team(), piece.type())));
    java.util.Map<Position, String> ids = pieceIds.assign(keys);

    List<ChessPiece> pieces = new ArrayList<>();
    snapshot
        .pieces()
        .forEach(
            piece ->
                pieces.add(
                    new ChessPiece(
                        ids.get(new Position(piece.x(), piece.y())),
                        toColor(piece.team()),
                        new edu.austral.dissis.chess.gui.Position(piece.y() + 1, piece.x() + 1),
                        piece.type().toLowerCase())));
    if (error != null) {
      return new GameState.InvalidMove(error);
    }
    if (snapshot.winner() != null) {
      return new GameState.GameOver(toColor(snapshot.winner()));
    }
    return new GameState.Playing(
        new BoardSize(snapshot.columns(), snapshot.rows()),
        pieces,
        toColor(snapshot.activeTeam()),
        false,
        false);
  }

  private static PlayerColor toColor(String team) {
    return team.equals(ChessTeams.WHITE.name()) ? PlayerColor.WHITE : PlayerColor.BLACK;
  }

  private static Position toEngine(edu.austral.dissis.chess.gui.Position position) {
    return new Position(position.getColumn() - 1, position.getRow() - 1);
  }
}
