package edu.austral.dissis.chess.engine.multiplayer;

import com.fasterxml.jackson.core.type.TypeReference;
import edu.austral.ingsis.clientserver.Message;
import edu.austral.ingsis.clientserver.Server;
import edu.austral.ingsis.clientserver.ServerConnectionListener;
import edu.austral.ingsis.clientserver.netty.server.NettyServerBuilder;
import edu.austral.ingsis.clientserver.serialization.json.JsonDeserializer;
import edu.austral.ingsis.clientserver.serialization.json.JsonSerializer;
import java.io.IOException;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

//maneja la red y asigna los roles
public final class OnlineServer implements AutoCloseable {
  private final String bindHost;
  private final int requestedPort;
  private final AuthoritativeMatch match; //partida oficial
  private final Map<String, Connection> connections = new ConcurrentHashMap<>(); //guarda clientes conectados
  private final Map<String, PendingConnection> pendingConnections = new ConcurrentHashMap<>();
  private final java.util.Set<String> closedClients = ConcurrentHashMap.newKeySet();
  private final ScheduledExecutorService connectionScheduler =
      Executors.newSingleThreadScheduledExecutor(
          runnable -> {
            Thread thread = new Thread(runnable, "online-server-connection-registration");
            thread.setDaemon(true);
            return thread;
          });
  private volatile boolean whiteAssigned;
  private volatile boolean blackAssigned;
  private volatile boolean running;
  private Server server;

  public OnlineServer(String bindHost, int port, OnlineGameDefinition definition) {
    this.bindHost = bindHost;
    this.requestedPort = port;
    this.match = new AuthoritativeMatch(definition);
  }

  //arranca y mnaeja el puerto ocupado
  public synchronized void start() throws IOException {
    if (running) {
      return;
    }
    NettyServerBuilder builder =
        new NettyServerBuilder(new JsonDeserializer(), new JsonSerializer())
            .withPort(requestedPort)
            .withConnectionListener(new ConnectionListener())
            .addMessageListener(
                OnlineMessageTypes.MOVE,
                new TypeReference<Message<MovePayload>>() {},
                message -> handleMove(message.getPayload()));
    server = builder.build();
    try {
      server.start();
    } catch (RuntimeException exception) {
      //recorre las causas
      BindException bindException = findBindException(exception);
      if (bindException == null) {
        throw exception;
      }
      server = null;
      throw new IOException(
          "No se pudo iniciar el servidor en el puerto "
              + requestedPort
              + ". El puerto ya está ocupado; use CHESS_SERVER_PORT con otro valor.",
          bindException);
    }
    running = true;
  }

  private static BindException findBindException(Throwable error) {
    Throwable current = error;
    while (current != null) {
      if (current instanceof BindException bindException) {
        return bindException;
      }
      current = current.getCause();
    }
    return null;
  }

  public int port() {
    if (!running) {
      throw new IllegalStateException("El servidor todavía no inició");
    }
    return requestedPort;
  }

  public OnlineClient connectLocalWhite(OnlineClient.Listener listener) throws IOException {
    if (!running) {
      throw new IllegalStateException("El servidor todavía no inició");
    }
    OnlineClient client =
        OnlineClient.connect(
            new InetSocketAddress("127.0.0.1", port()), "server-local", true, listener);
    try {
      if (!client.awaitRoleAssignment(3, TimeUnit.SECONDS) || client.role() != PlayerRole.WHITE) {
        client.close();
        throw new IOException("El cliente local no pudo obtener el rol de blancas");
      }
    } catch (InterruptedException exception) {
      client.close();
      Thread.currentThread().interrupt();
      throw new IOException("Se interrumpió la conexión del cliente local", exception);
    }
    return client;
  }

  //asigna x orden de llegada
  private synchronized PlayerRole assignRole() {
    if (!whiteAssigned) {
      whiteAssigned = true;
      return PlayerRole.WHITE;
    }
    if (!blackAssigned) {
      blackAssigned = true;
      return PlayerRole.BLACK;
    }
    return PlayerRole.SPECTATOR;
  }

  //
  private void handleMove(MovePayload payload) {
    Connection sender = connections.get(payload.token());
    if (sender == null) {
      return;
    }
    AuthoritativeMatch.MoveResult result =
        match.apply(
            sender.role,
            new MoveCommand(
                payload.revision(),
                new edu.austral.dissis.chess.engine.common.Position(
                    payload.fromX(), payload.fromY()),
                new edu.austral.dissis.chess.engine.common.Position(payload.toX(), payload.toY())));
    if (!result.accepted()) {
      send(
          sender,
          OnlineMessageTypes.MOVE_REJECTED,
          new MoveRejectedPayload(result.reason(), match.snapshot(sender.role).revision()));
      sendState(sender);
      return;
    }
    broadcastState();
  }

  private void sendState(Connection connection) {
    send(connection, OnlineMessageTypes.STATE, match.snapshot(connection.role));
  }

  private void broadcastState() {
    connections.values().forEach(this::sendState);
  }

  private void send(Connection connection, String type, Object payload) {
    if (server != null) {
      server.sendMessage(connection.clientId, new Message<>(type, payload));
    }
  }

  @Override
  public synchronized void close() {
    running = false;
    connectionScheduler.shutdownNow();
    connections.clear();
    pendingConnections.clear();
    closedClients.clear();
    if (server != null) {
      server.stop();
    }
  }

  private final class ConnectionListener implements ServerConnectionListener {
    @Override
    public void handleClientConnection(String clientId) {
      closedClients.remove(clientId);
      connectionScheduler.schedule(
          () -> registerConnection(clientId, 0), 10, TimeUnit.MILLISECONDS);
    }

    private void registerConnection(String clientId, int attempt) {
      if (!running || closedClients.contains(clientId)) {
        return;
      }
      PendingConnection pending =
          pendingConnections.computeIfAbsent(
              clientId,
              ignored ->
                  new PendingConnection(
                      new Connection(clientId, assignRole(), UUID.randomUUID().toString())));
      Connection connection = pending.connection;
      connections.putIfAbsent(connection.token, connection);
      try {
        send(
            connection,
            OnlineMessageTypes.ROLE_ASSIGNED,
            new RoleAssignedPayload(
                connection.token,
                connection.role,
                match.snapshot(connection.role).gameId(),
                match.snapshot(connection.role).variantId()));
        sendState(connection);
        pendingConnections.remove(clientId, pending);
      } catch (IllegalArgumentException exception) {
        if (attempt < 50 && running) {
          connectionScheduler.schedule(
              () -> registerConnection(clientId, attempt + 1), 10, TimeUnit.MILLISECONDS);
        } else {
          pendingConnections.remove(clientId, pending);
          connections.remove(connection.token, connection);
        }
      }
    }

    @Override
    public void handleClientConnectionClosed(String clientId) {
      closedClients.add(clientId);
      pendingConnections.remove(clientId);
      connections.values().removeIf(connection -> connection.clientId.equals(clientId));
    }
  }

  private static final class PendingConnection {
    private final Connection connection;

    private PendingConnection(Connection connection) {
      this.connection = connection;
    }
  }

  private static final class Connection {
    private final String clientId;
    private final PlayerRole role;
    private final String token;

    private Connection(String clientId, PlayerRole role, String token) {
      this.clientId = clientId;
      this.role = role;
      this.token = token;
    }
  }
}
