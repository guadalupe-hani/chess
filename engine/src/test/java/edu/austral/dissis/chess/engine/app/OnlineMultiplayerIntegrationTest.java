package edu.austral.dissis.chess.engine.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.multiplayer.AuthoritativeMatch;
import edu.austral.dissis.chess.engine.multiplayer.GameSnapshot;
import edu.austral.dissis.chess.engine.multiplayer.MoveRejectedMessage;
import edu.austral.dissis.chess.engine.multiplayer.OnlineClient;
import edu.austral.dissis.chess.engine.multiplayer.OnlineGameDefinition;
import edu.austral.dissis.chess.engine.multiplayer.OnlineRegistry;
import edu.austral.dissis.chess.engine.multiplayer.OnlineServer;
import edu.austral.dissis.chess.engine.multiplayer.PlayerRole;
import edu.austral.dissis.chess.engine.multiplayer.ProtocolErrorMessage;
import edu.austral.dissis.chess.engine.multiplayer.RoleAssignedMessage;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class OnlineMultiplayerIntegrationTest {
  private final OnlineRegistry registry = GameRegistrations.defaultRegistry();
  private OnlineServer server;

  private OnlineGameDefinition chess() {
    return registry.require("chess", "standard");
  }

  @AfterEach
  void tearDown() {
    if (server != null) {
      server.close();
    }
  }

  @Test
  void snapshotsUseTheSelectedGameAndVariantDefinition() {
    final GameSnapshot checkers =
        new AuthoritativeMatch(registry.require("checkers", "international"))
            .snapshot(PlayerRole.WHITE);
    final GameSnapshot capablanca =
        new AuthoritativeMatch(registry.require("chess", "capablanca")).snapshot(PlayerRole.WHITE);

    assertEquals("checkers", checkers.gameId());
    assertEquals(10, checkers.columns());
    assertEquals(10, checkers.rows());
    assertEquals("capablanca", capablanca.variantId());
    assertEquals(10, capablanca.columns());
    assertEquals(8, capablanca.rows());

    AuthoritativeMatch match = new AuthoritativeMatch(chess());
    assertFalse(match.snapshot(PlayerRole.WHITE).legalMoves().isEmpty());
    assertTrue(match.snapshot(PlayerRole.BLACK).legalMoves().isEmpty());
    assertTrue(match.snapshot(PlayerRole.SPECTATOR).legalMoves().isEmpty());
  }

  @Test
  void assignsBlackToFirstRemoteAndSpectatorToTheNextClient() throws Exception {
    server = new OnlineServer("127.0.0.1", freePort(), chess());
    server.start();
    OnlineClient local = server.connectLocalWhite(new NoopListener());
    CountDownLatch blackAssigned = new CountDownLatch(1);
    CountDownLatch spectatorAssigned = new CountDownLatch(1);
    final OnlineClient black =
        OnlineClient.connect(
            "127.0.0.1",
            server.port(),
            "black",
            false,
            new RoleListener(PlayerRole.BLACK, blackAssigned));
    final OnlineClient spectator =
        OnlineClient.connect(
            "127.0.0.1",
            server.port(),
            "spectator",
            false,
            new RoleListener(PlayerRole.SPECTATOR, spectatorAssigned));

    assertTrue(blackAssigned.await(3, TimeUnit.SECONDS));
    assertTrue(spectatorAssigned.await(3, TimeUnit.SECONDS));
    assertEquals(PlayerRole.WHITE, local.role());
    assertEquals(PlayerRole.BLACK, black.role());
    assertEquals(PlayerRole.SPECTATOR, spectator.role());
    local.close();
    black.close();
    spectator.close();
  }

  @Test
  void whiteMoveIsBroadcastAndSpectatorMovesAreRejected() throws Exception {
    server = new OnlineServer("127.0.0.1", freePort(), chess());
    server.start();
    CountDownLatch whiteState = new CountDownLatch(2);
    CountDownLatch blackState = new CountDownLatch(2);
    OnlineClient local = server.connectLocalWhite(new CountingListener(whiteState));
    OnlineClient black =
        OnlineClient.connect(
            "127.0.0.1", server.port(), "black", false, new CountingListener(blackState));
    OnlineClient spectator =
        OnlineClient.connect("127.0.0.1", server.port(), "spectator", false, new NoopListener());
    awaitRole(local, PlayerRole.WHITE);
    awaitRole(black, PlayerRole.BLACK);
    awaitRole(spectator, PlayerRole.SPECTATOR);
    awaitSnapshot(local);
    awaitSnapshot(black);
    awaitSnapshot(spectator);

    local.sendMove(new Position(0, 6), new Position(0, 5));
    assertTrue(blackState.await(3, TimeUnit.SECONDS));
    assertTrue(
        black.snapshot().pieces().stream().anyMatch(piece -> piece.x() == 0 && piece.y() == 5));

    assertThrows(
        IOException.class, () -> spectator.sendMove(new Position(0, 1), new Position(0, 2)));
    assertEquals(1, black.snapshot().revision());
    local.close();
    black.close();
    spectator.close();
  }

  private static void awaitRole(OnlineClient client, PlayerRole expected) throws Exception {
    assertTrue(client.awaitRoleAssignment(3, TimeUnit.SECONDS));
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
    while (System.nanoTime() < deadline && client.role() != expected) {
      Thread.sleep(10);
    }
    assertEquals(expected, client.role());
  }

  private static void awaitSnapshot(OnlineClient client) throws Exception {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
    while (System.nanoTime() < deadline && client.snapshot() == null) {
      Thread.sleep(10);
    }
    assertTrue(client.snapshot() != null);
  }

  private static int freePort() throws IOException {
    try (ServerSocket socket = new ServerSocket(0)) {
      return socket.getLocalPort();
    }
  }

  private static class NoopListener implements OnlineClient.Listener {
    @Override
    public void onRoleAssigned(RoleAssignedMessage message) {}

    @Override
    public void onState(GameSnapshot snapshot) {}

    @Override
    public void onRejected(MoveRejectedMessage message) {}

    @Override
    public void onProtocolError(ProtocolErrorMessage message) {}

    @Override
    public void onDisconnected(IOException exception) {}
  }

  private static final class RoleListener extends NoopListener {
    private final PlayerRole expected;
    private final CountDownLatch latch;

    private RoleListener(PlayerRole expected, CountDownLatch latch) {
      this.expected = expected;
      this.latch = latch;
    }

    @Override
    public void onRoleAssigned(RoleAssignedMessage message) {
      if (message.role() == expected) {
        latch.countDown();
      }
    }
  }

  private static final class CountingListener extends NoopListener {
    private final CountDownLatch states;

    private CountingListener(CountDownLatch states) {
      this.states = states;
    }

    @Override
    public void onState(GameSnapshot snapshot) {
      states.countDown();
    }
  }
}
