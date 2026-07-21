package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.GameState;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Turn;
import edu.austral.dissis.chess.engine.common.TurnContinuation;
import edu.austral.dissis.chess.engine.common.TurnPolicy;
import java.util.Optional;

final class CheckersTurnPolicy implements TurnPolicy {
  @Override
  public int movesPerTurn(int turnNumber) {
    return 1;
  }

  @Override
  public GameState afterMove(
      GameState current, Board next, Turn turn, boolean captured, MoveRuleset ruleset) {
    if (!captured) {
      return new GameState(next, current.turnNumber() + 1, 0);
    }
    int previousCaptures = current.continuation().map(TurnContinuation::capturesMade).orElse(0);
    int required =
        current
            .continuation()
            .map(TurnContinuation::requiredCaptures)
            .orElseGet(() -> CheckersMoves.maxCaptures(current.board(), turn.team()));
    Piece moved = next.getPiece(turn.end()).orElseThrow();
    boolean promoted =
        current
                .board()
                .getPiece(turn.start())
                .map(piece -> piece.type() == CheckersPieceType.MAN)
                .orElse(false)
            && moved.type() == CheckersPieceType.KING;
    boolean canContinue =
        !promoted
            && previousCaptures + 1 < required
            && CheckersMoves.maxCapturesFrom(next, turn.end(), moved) > 0;
    if (canContinue) {
      return new GameState(
          next,
          current.turnNumber(),
          current.movesMadeThisTurn() + 1,
          Optional.of(new TurnContinuation(turn.end(), previousCaptures + 1, required)));
    }
    return new GameState(next, current.turnNumber() + 1, 0);
  }
}
