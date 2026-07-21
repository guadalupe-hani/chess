package edu.austral.dissis.chess.engine.common;

public final class StandardTurnPolicy implements TurnPolicy {

  @Override
  public int movesPerTurn(int turnNumber) {
    return 1;
  }
}
