package edu.austral.dissis.chess.engine.common;

public interface TurnPolicy {
  int movesPerTurn(int turnNumber);

  default GameState afterMove(
      GameState current, Board next, Turn turn, boolean captured, MoveRuleset ruleset) {
    int moves = current.movesMadeThisTurn() + 1;
    boolean turnComplete = moves >= movesPerTurn(current.turnNumber());
    return new GameState(
        next,
        turnComplete ? current.turnNumber() + 1 : current.turnNumber(),
        turnComplete ? 0 : moves);
  }
}
