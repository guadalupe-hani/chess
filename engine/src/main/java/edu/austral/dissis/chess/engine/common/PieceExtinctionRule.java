package edu.austral.dissis.chess.engine.common;

import java.util.List;
import java.util.Optional;

public final class PieceExtinctionRule implements WinCondition {
  @Override
  public Optional<GameOver> check(Board board, List<Team> teams) {
    return teams.stream()
        .filter(
            team -> board.pieces().values().stream().noneMatch(piece -> piece.team().equals(team)))
        .findFirst()
        .flatMap(lost -> teams.stream().filter(team -> !team.equals(lost)).findFirst())
        .map(GameOver::new);
  }
}
