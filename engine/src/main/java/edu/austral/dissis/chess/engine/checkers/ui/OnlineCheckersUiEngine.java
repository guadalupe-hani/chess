package edu.austral.dissis.chess.engine.checkers.ui;

import edu.austral.dissis.chess.engine.checkers.CheckersPieceType;
import edu.austral.dissis.chess.engine.checkers.CheckersTeams;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.multiplayer.GameSnapshot;
import edu.austral.dissis.chess.engine.multiplayer.MoveRejectedMessage;
import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.ProtocolErrorMessage;
import edu.austral.dissis.chess.engine.multiplayer.RoleAssignedMessage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class OnlineCheckersUiEngine implements CheckersUiController, OnlineClient.Listener {
  private final OnlineClient client;
  private final List<Consumer<CheckersUiState>> listeners = new CopyOnWriteArrayList<>();
  private volatile edu.austral.dissis.chess.engine.multiplayer.PlayerRole role =
      edu.austral.dissis.chess.engine.multiplayer.PlayerRole.SPECTATOR;
  private volatile CheckersUiState state = emptyState();

  public OnlineCheckersUiEngine(OnlineClient client) {
    this.client = client;
    client.setListener(this);
  }

  @Override
  public CheckersUiState state() {
    return state;
  }

  @Override
  public Set<Position> legalDestinations(Position from) {
    GameSnapshot snapshot = client.snapshot();
    if (snapshot == null
        || role == edu.austral.dissis.chess.engine.multiplayer.PlayerRole.SPECTATOR) {
      return Set.of();
    }
    if (!role.controlsTeam(snapshot.activeTeam())) {
      return Set.of();
    }
    boolean ownPiece =
        snapshot.pieces().stream()
            .anyMatch(
                piece ->
                    piece.x() == from.x()
                        && piece.y() == from.y()
                        && role.controlsTeam(piece.team()));
    if (!ownPiece) {
      return Set.of();
    }
    return snapshot.legalMoves().stream()
        .filter(move -> move.fromX() == from.x() && move.fromY() == from.y())
        .map(move -> new Position(move.toX(), move.toY()))
        .collect(java.util.stream.Collectors.toUnmodifiableSet());
  }

  @Override
  public CheckersUiState move(Position from, Position to) {
    try {
      client.sendMove(from, to);
    } catch (IOException exception) {
      publish(
          new CheckersUiState(
              state.board(),
              state.activeTeam(),
              state.canUndo(),
              state.canRedo(),
              state.gameOver(),
              java.util.Optional.of(exception.getMessage())));
    }
    return state;
  }

  @Override
  public CheckersUiState undo() {
    return state;
  }

  @Override
  public CheckersUiState redo() {
    return state;
  }

  @Override
  public void addStateListener(Consumer<CheckersUiState> listener) {
    listeners.add(listener);
    listener.accept(state);
  }

  @Override
  public void onRoleAssigned(RoleAssignedMessage message) {
    role = message.role();
  }

  @Override
  public void onState(GameSnapshot snapshot) {
    Board board = toBoard(snapshot);
    java.util.Optional<GameOver> gameOver =
        snapshot.winner() == null
            ? java.util.Optional.empty()
            : java.util.Optional.of(new GameOver(new Team(snapshot.winner())));
    publish(
        new CheckersUiState(
            board,
            new Team(snapshot.activeTeam()),
            false,
            false,
            gameOver,
            java.util.Optional.ofNullable(snapshot.error())));
  }

  @Override
  public void onRejected(MoveRejectedMessage message) {
    publish(
        new CheckersUiState(
            state.board(),
            state.activeTeam(),
            false,
            false,
            state.gameOver(),
            java.util.Optional.of(message.reason())));
  }

  @Override
  public void onProtocolError(ProtocolErrorMessage message) {
    publish(
        new CheckersUiState(
            state.board(),
            state.activeTeam(),
            false,
            false,
            state.gameOver(),
            java.util.Optional.of(message.reason())));
  }

  @Override
  public void onDisconnected(IOException exception) {
    publish(
        new CheckersUiState(
            state.board(),
            state.activeTeam(),
            false,
            false,
            state.gameOver(),
            java.util.Optional.of("Conexión perdida")));
  }

  private void publish(CheckersUiState next) {
    state = next;
    listeners.forEach(listener -> listener.accept(next));
  }

  private static Board toBoard(GameSnapshot snapshot) {
    HashMap<Position, Piece> pieces = new HashMap<>();
    snapshot
        .pieces()
        .forEach(
            piece -> {
              CheckersPieceType type = CheckersPieceType.valueOf(piece.type());
              Team team = new Team(piece.team());
              pieces.put(
                  new Position(piece.x(), piece.y()), new Piece(type, team, List.of(), false));
            });
    return new Board(snapshot.columns(), snapshot.rows(), pieces);
  }

  private static CheckersUiState emptyState() {
    return new CheckersUiState(
        new Board(8, 8, java.util.Map.of()),
        CheckersTeams.WHITE,
        false,
        false,
        java.util.Optional.empty(),
        java.util.Optional.empty());
  }
}
