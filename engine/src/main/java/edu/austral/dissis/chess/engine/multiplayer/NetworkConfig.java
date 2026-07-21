package edu.austral.dissis.chess.engine.multiplayer;

public final class NetworkConfig {
  public static final String SERVER_BIND_HOST = "0.0.0.0";
  public static final String SERVER_HOST = configuredHost("CHESS_SERVER_HOST", "127.0.0.1");
  public static final int SERVER_PORT = configuredPort("CHESS_SERVER_PORT", 5000);
  public static final String DEFAULT_GAME_ID = resolveHost(System.getenv("CHESS_GAME"), "chess");
  public static final String DEFAULT_VARIANT_ID =
      resolveHost(System.getenv("CHESS_VARIANT"), "standard");

  private NetworkConfig() {}

  static String configuredHost(String environmentVariable, String defaultHost) {
    return resolveHost(System.getenv(environmentVariable), defaultHost);
  }

  static int configuredPort(String environmentVariable, int defaultPort) {
    return parsePort(environmentVariable, System.getenv(environmentVariable), defaultPort);
  }

  static String resolveHost(String value, String defaultHost) {
    return value == null || value.isBlank() ? defaultHost : value.trim();
  }

  static int parsePort(String environmentVariable, String value, int defaultPort) {
    if (value == null || value.isBlank()) {
      return defaultPort;
    }
    try {
      int port = Integer.parseInt(value.trim());
      if (port < 1 || port > 65535) {
        throw new IllegalArgumentException(
            environmentVariable + " debe estar entre 1 y 65535, pero recibió " + value);
      }
      return port;
    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException(
          environmentVariable + " debe ser un número de puerto válido, pero recibió " + value,
          exception);
    }
  }
}
