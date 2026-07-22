package edu.austral.dissis.chess.engine.common;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// tipo especifico de pieza (watched)
public record ExtinctionRule(PieceType watched) implements WinCondition {

  @Override
  public Optional<GameOver> check(Board board, List<Team> teams) {
    Set<Team> survivors = teamsHaving(board, watched);
    //hay alguno que no este en survivors -> true
    boolean someoneExtinct = teams.stream().anyMatch(team -> !survivors.contains(team));
    return someoneExtinct ? winnerAmong(survivors) : Optional.empty();
  }

  private Optional<GameOver> winnerAmong(Set<Team> survivors) {
    return survivors.stream().findFirst().map(GameOver::new);
  }

  private Set<Team> teamsHaving(Board board, PieceType type) {
    //set de los teams que tienen una pieza
    return board.pieces().values().stream()
        .filter(piece -> piece.type() == type)
        .map(Piece::team)
        .collect(Collectors.toSet());
  }
}
