package edu.austral.dissis.chess.engine.common;

import java.util.Optional;

public record GameState(
    Board board, int turnNumber, int movesMadeThisTurn, Optional<TurnContinuation> continuation) {

  public GameState {
    continuation = continuation == null ? Optional.empty() : continuation;
  }

  public GameState(Board board, int turnNumber, int movesMadeThisTurn) {
    this(board, turnNumber, movesMadeThisTurn, Optional.empty());
  }
}
