package edu.austral.dissis.chess.engine.common;

import java.util.List;
import java.util.Optional;

public final class PieceExtinctionRule implements WinCondition {
  @Override
  public Optional<GameOver> check(Board board, List<Team> teams) {
    return teams.stream()
            //obtiene todas las piezas y toma el primero que no tiene (perdio)
        .filter(
            team -> board.pieces().values().stream().noneMatch(piece -> piece.team().equals(team)))
        .findFirst()
        .flatMap(lost -> teams.stream().filter(team -> !team.equals(lost)).findFirst())
        .map(GameOver::new); //crea el reusltado
  }
}
