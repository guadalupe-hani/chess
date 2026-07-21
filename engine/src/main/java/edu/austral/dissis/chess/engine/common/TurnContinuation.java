package edu.austral.dissis.chess.engine.common;

public record TurnContinuation(Position requiredStart, int capturesMade, int requiredCaptures) {
  public TurnContinuation {
    if (capturesMade < 0 || requiredCaptures < 1 || capturesMade >= requiredCaptures) {
      throw new IllegalArgumentException("Estado de continuación de turno inválido");
    }
  }
}
