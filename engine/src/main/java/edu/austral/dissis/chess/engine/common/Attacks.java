package edu.austral.dissis.chess.engine.common;

public final class Attacks {

  private Attacks() {}

  public static boolean isAttackedByEnemy(Board board, Position target, Team friendly) {
    return board.pieces().entrySet().stream()
        .filter(entry -> !entry.getValue().team().equals(friendly)) //se fija que sea enemiga
        .anyMatch(
            entry -> entry.getValue().attackedSquares(entry.getKey(), board).contains(target));
  }
}
