package edu.austral.dissis.chess.engine.common;

public final class ProgressiveTurnPolicy implements TurnPolicy {

  @Override
  public int movesPerTurn(int turnNumber) {
    return turnNumber;
  }
}
