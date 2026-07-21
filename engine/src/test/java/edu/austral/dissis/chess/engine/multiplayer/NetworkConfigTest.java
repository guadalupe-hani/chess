package edu.austral.dissis.chess.engine.multiplayer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class NetworkConfigTest {
  @Test
  void usesDefaultsWhenEnvironmentValuesAreEmpty() {
    assertEquals("127.0.0.1", NetworkConfig.resolveHost("", "127.0.0.1"));
    assertEquals(5000, NetworkConfig.parsePort("CHESS_SERVER_PORT", "", 5000));
  }

  @Test
  void trimsAndParsesConfiguredPort() {
    assertEquals(5001, NetworkConfig.parsePort("CHESS_SERVER_PORT", " 5001 ", 5000));
  }

  @Test
  void rejectsInvalidPortValues() {
    assertThrows(
        IllegalArgumentException.class,
        () -> NetworkConfig.parsePort("CHESS_SERVER_PORT", "0", 5000));
    assertThrows(
        IllegalArgumentException.class,
        () -> NetworkConfig.parsePort("CHESS_SERVER_PORT", "not-a-port", 5000));
  }
}
