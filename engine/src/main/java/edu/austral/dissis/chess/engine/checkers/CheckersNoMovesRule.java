package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.GameOver;
import edu.austral.dissis.chess.engine.common.GameState;
import edu.austral.dissis.chess.engine.common.LegalMove;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.engine.common.WinCondition;
import java.util.List;
import java.util.Optional;

final class CheckersNoMovesRule implements WinCondition {
  private final MoveRuleset ruleset;

  CheckersNoMovesRule(MoveRuleset ruleset) {
    this.ruleset = ruleset;
  }

  @Override
  public Optional<GameOver> check(Board board, List<Team> teams) {
    return Optional.empty();
  }

  @Override
  public Optional<GameOver> check(GameState state, Board board, List<Team> teams) {
    Team active = teams.get((state.turnNumber() - 1) % teams.size());
    boolean hasMove =
        board.pieces().entrySet().stream()
            .filter(entry -> entry.getValue().team().equals(active))
            .anyMatch(entry -> hasLegalMove(state, entry.getKey(), entry.getValue()));
    if (hasMove) {
      return Optional.empty();
    }
    return teams.stream().filter(team -> !team.equals(active)).findFirst().map(GameOver::new);
  }

  private boolean hasLegalMove(GameState state, Position from, Piece piece) {
    return piece.legalDestinations(from, state.board()).stream()
        .map(to -> ruleset.resolve(state, new Turn(from, to, piece.team())))
        .anyMatch(LegalMove.class::isInstance);
  }
}
