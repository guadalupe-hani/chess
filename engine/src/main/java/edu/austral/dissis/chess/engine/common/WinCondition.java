package edu.austral.dissis.chess.engine.common;

import java.util.List;
import java.util.Optional;

public interface WinCondition {
  //metodo simple
  Optional<GameOver> check(Board board, List<Team> teams);

  //metodo con game state
  default Optional<GameOver> check(GameState state, Board board, List<Team> teams) {
    return check(board, teams);
  }
}
