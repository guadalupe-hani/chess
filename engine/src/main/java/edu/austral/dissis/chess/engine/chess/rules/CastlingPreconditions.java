package edu.austral.dissis.chess.engine.chess.rules;

import edu.austral.dissis.chess.engine.chess.CastlingConfiguration;
import edu.austral.dissis.chess.engine.chess.ChessAttacks;
import edu.austral.dissis.chess.engine.common.Attacks;
import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.MoveValidation;
import edu.austral.dissis.chess.engine.common.Position;
import edu.austral.dissis.chess.engine.common.Team;
import edu.austral.dissis.chess.engine.common.Turn;
import java.util.Optional;

public final class CastlingPreconditions implements MoveValidation {
  private final CastlingConfiguration configuration;

  public CastlingPreconditions() {
    this(CastlingConfiguration.standard());
  }

  public CastlingPreconditions(CastlingConfiguration configuration) {
    this.configuration = configuration;
  }

  @Override
  public Optional<String> validate(Board board, Turn turn) {
    if (!configuration.isCastling(board, turn)) {
      return Optional.empty();
    }
    Team team = turn.team();
    if (ChessAttacks.isInCheck(board, team)) {
      return Optional.of("no se puede enrocar estando en jaque");
    }
    int step = Integer.signum(dx(turn));
    Position current = turn.start().add(step, 0);
    while (!current.equals(turn.end())) {
      if (Attacks.isAttackedByEnemy(board, current, team)) {
        return Optional.of("el rey no puede pasar por una casilla atacada");
      }
      current = current.add(step, 0);
    }
    return Attacks.isAttackedByEnemy(board, turn.end(), team)
        ? Optional.of("el rey no puede terminar en una casilla atacada")
        : Optional.empty();
  }

  private int dx(Turn turn) {
    return turn.end().x() - turn.start().x();
  }
}
