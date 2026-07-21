package edu.austral.dissis.chess.engine.chess;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.LegalMove;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.engine.common.WinCondition;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class CheckmateRule implements WinCondition {

  private final MoveRuleset ruleset;

  public CheckmateRule(MoveRuleset ruleset) {
    this.ruleset = ruleset;
  }

  @Override
  public Optional<GameOver> check(Board board, List<Team> teams) {
    return teams.stream()
        .filter(team -> isCheckmated(board, team))
        .findFirst()
        .flatMap(loser -> winnerOtherThan(teams, loser));
  }

  private boolean isCheckmated(Board board, Team team) {
    return ChessAttacks.isInCheck(board, team) && !hasLegalMove(board, team);
  }

  private boolean hasLegalMove(Board board, Team team) {
    return teamPieces(board, team).anyMatch(entry -> escapes(board, team, entry));
  }

  private boolean escapes(Board board, Team team, Map.Entry<Position, Piece> entry) {
    return entry.getValue().legalDestinations(entry.getKey(), board).stream()
        .anyMatch(
            to -> ruleset.resolve(board, new Turn(entry.getKey(), to, team)) instanceof LegalMove);
  }

  private Stream<Map.Entry<Position, Piece>> teamPieces(Board board, Team team) {
    return board.pieces().entrySet().stream().filter(entry -> entry.getValue().team().equals(team));
  }

  private Optional<GameOver> winnerOtherThan(List<Team> teams, Team loser) {
    return teams.stream().filter(team -> !team.equals(loser)).findFirst().map(GameOver::new);
  }
}
