package edu.austral.dissis.chess.engine.multiplayer;

import com.fasterxml.jackson.core.type.TypeReference;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.ingsis.clientserver.Client;
import edu.austral.ingsis.clientserver.ClientConnectionListener;
import edu.austral.ingsis.clientserver.Message;
import edu.austral.ingsis.clientserver.netty.client.NettyClientBuilder;
import edu.austral.ingsis.clientserver.serialization.json.JsonDeserializer;
import edu.austral.ingsis.clientserver.serialization.json.JsonSerializer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class OnlineClient implements AutoCloseable {
  private final Client client;
  private volatile Listener listener;
  private volatile RoleAssignedMessage assignment;
  private volatile PlayerRole role = PlayerRole.SPECTATOR;
  private volatile GameSnapshot snapshot;
  private volatile boolean closed;
  private final CountDownLatch assignmentReceived = new CountDownLatch(1);
  private final CopyOnWriteArrayList<Consumer<PlayerRole>> roleListeners =
      new CopyOnWriteArrayList<>();

  private OnlineClient(Client client, Listener listener) {
    this.client = client;
    this.listener = listener;
  }

  public static OnlineClient connect(
      String host, int port, String name, boolean localWhite, Listener listener) {
    return connect(new InetSocketAddress(host, port), name, localWhite, listener);
  }

  public static OnlineClient connect(
      InetSocketAddress address, String name, boolean localWhite, Listener listener) {
    OnlineClient[] holder = new OnlineClient[1];
    NettyClientBuilder builder =
        new NettyClientBuilder(new JsonDeserializer(), new JsonSerializer())
            .withAddress(address)
            .withConnectionListener(
                new ClientConnectionListener() {
                  @Override
                  public void handleConnection() {}

                  @Override
                  public void handleConnectionClosed() {
                    OnlineClient owner = holder[0];
                    if (owner != null && !owner.closed && owner.listener != null) {
                      owner.listener.onDisconnected(
                          new IOException("Conexión cerrada por el servidor"));
                    }
                  }
                });
    builder
        .addMessageListener(
            OnlineMessageTypes.ROLE_ASSIGNED,
            new TypeReference<Message<RoleAssignedPayload>>() {},
            message -> holder[0].onRoleAssigned(message.getPayload()))
        .addMessageListener(
            OnlineMessageTypes.STATE,
            new TypeReference<Message<GameSnapshot>>() {},
            message -> holder[0].onState(message.getPayload()))
        .addMessageListener(
            OnlineMessageTypes.MOVE_REJECTED,
            new TypeReference<Message<MoveRejectedPayload>>() {},
            message -> holder[0].onRejected(message.getPayload()))
        .addMessageListener(
            OnlineMessageTypes.PROTOCOL_ERROR,
            new TypeReference<Message<ProtocolErrorPayload>>() {},
            message -> holder[0].onProtocolError(message.getPayload()));
    OnlineClient wrapper = new OnlineClient(builder.build(), listener);
    holder[0] = wrapper;
    wrapper.client.connect();
    return wrapper;
  }

  public PlayerRole role() {
    return role;
  }

  public GameSnapshot snapshot() {
    return snapshot;
  }

  public void setListener(Listener listener) {
    this.listener = listener;
    RoleAssignedMessage currentAssignment = assignment;
    GameSnapshot currentSnapshot = snapshot;
    if (currentAssignment != null) {
      listener.onRoleAssigned(currentAssignment);
    }
    if (currentSnapshot != null) {
      listener.onState(currentSnapshot);
    }
  }

  public void addRoleListener(Consumer<PlayerRole> roleListener) {
    roleListeners.add(roleListener);
    RoleAssignedMessage currentAssignment = assignment;
    if (currentAssignment != null) {
      roleListener.accept(currentAssignment.role());
    }
  }

  public boolean awaitRoleAssignment(long timeout, TimeUnit unit) throws InterruptedException {
    return assignmentReceived.await(timeout, unit);
  }

  public synchronized void sendMove(Position from, Position to) throws IOException {
    if (closed) {
      throw new IOException("Cliente cerrado");
    }
    if (assignment == null) {
      throw new IOException("El servidor todavía no asignó un rol");
    }
    if (role == PlayerRole.SPECTATOR) {
      throw new IOException("Los espectadores no pueden mover");
    }
    GameSnapshot currentSnapshot = snapshot;
    if (currentSnapshot == null) {
      throw new IOException("El tablero todavía no está disponible");
    }
    if (!role.controlsTeam(currentSnapshot.activeTeam())) {
      throw new IOException("Todavía no es tu turno");
    }
    PieceSnapshot piece =
        currentSnapshot.pieces().stream()
            .filter(candidate -> candidate.x() == from.x() && candidate.y() == from.y())
            .findFirst()
            .orElse(null);
    if (piece == null || !role.controlsTeam(piece.team())) {
      throw new IOException("Solo podés mover piezas de tu color");
    }
    long revision = currentSnapshot.revision();
    client.send(
        new Message<>(
            OnlineMessageTypes.MOVE,
            new MovePayload(assignment.token(), revision, from.x(), from.y(), to.x(), to.y())));
  }

  @Override
  public synchronized void close() {
    if (!closed) {
      closed = true;
      client.closeConnection();
    }
  }

  private void onRoleAssigned(RoleAssignedPayload payload) {
    role = payload.role();
    assignment =
        new RoleAssignedMessage(
            payload.role(), payload.gameId(), payload.variantId(), payload.token());
    assignmentReceived.countDown();
    roleListeners.forEach(roleListener -> roleListener.accept(payload.role()));
    if (listener != null) {
      listener.onRoleAssigned(assignment);
    }
  }

  private void onState(GameSnapshot next) {
    snapshot = next;
    if (listener != null) {
      listener.onState(next);
    }
  }

  private void onRejected(MoveRejectedPayload payload) {
    if (listener != null) {
      listener.onRejected(new MoveRejectedMessage(payload.reason(), payload.revision()));
    }
  }

  private void onProtocolError(ProtocolErrorPayload payload) {
    if (listener != null) {
      listener.onProtocolError(new ProtocolErrorMessage(payload.reason()));
    }
  }

  public interface Listener {
    void onRoleAssigned(RoleAssignedMessage message);

    void onState(GameSnapshot snapshot);

    void onRejected(MoveRejectedMessage message);

    void onProtocolError(ProtocolErrorMessage message);

    void onDisconnected(IOException exception);
  }
}
