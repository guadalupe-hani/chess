package edu.austral.dissis.chess.engine.multiplayer;

public enum PlayerRole {
  WHITE,
  BLACK,
  SPECTATOR;

  public String displayName() {
    return switch (this) {
      case WHITE -> "Blancas";
      case BLACK -> "Negras";
      case SPECTATOR -> "Espectador";
    };
  }

  public boolean controlsTeam(String team) {
    return switch (this) {
      case WHITE -> "WHITE".equalsIgnoreCase(team) || "blancas".equalsIgnoreCase(team);
      case BLACK -> "BLACK".equalsIgnoreCase(team) || "negras".equalsIgnoreCase(team);
      case SPECTATOR -> false;
    };
  }
}
