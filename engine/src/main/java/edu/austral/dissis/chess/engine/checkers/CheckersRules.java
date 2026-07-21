package edu.austral.dissis.chess.engine.checkers;

import edu.austral.dissis.chess.engine.common.Board;
import edu.austral.dissis.chess.engine.common.GameState;
import edu.austral.dissis.chess.engine.common.MoveRuleset;
import edu.austral.dissis.chess.engine.common.MoveValidation;
import edu.austral.dissis.chess.engine.common.Piece;
import edu.austral.dissis.chess.engine.common.Turn;
import java.util.List;
import java.util.Optional;

final class CheckersRules {
  private CheckersRules() {}

  static MoveRuleset international() {
    return new MoveRuleset(
        List.of(new MandatoryMaximumCapture()),
        List.of(new CheckersCaptureEffect(), new PromotionEffect()),
        List.of(),
        (before, turn, after, base) -> CheckersMoves.isCapture(before, turn) || base);
  }

  private static final class MandatoryMaximumCapture implements MoveValidation {
    @Override
    public Optional<String> validate(Board board, Turn turn) {
      return validate(new GameState(board, 1, 0), board, turn);
    }

    @Override
    public Optional<String> validate(GameState state, Board board, Turn turn) {
      int capturedSoFar = state.continuation().map(context -> context.capturesMade()).orElse(0);
      int required =
          state
              .continuation()
              .map(context -> context.requiredCaptures())
              .orElseGet(() -> CheckersMoves.maxCaptures(board, turn.team()));
      boolean capture = CheckersMoves.isCapture(board, turn);
      if (required == 0) {
        return capture
            ? Optional.of("La captura no puede ser evaluada fuera de una secuencia")
            : Optional.empty();
      }
      if (!capture) {
        return Optional.of("Hay una captura obligatoria");
      }
      Board after =
          CheckersMoves.applyCapture(
              board, turn.start(), turn.end(), board.getPiece(turn.start()).orElseThrow());
      int possible =
          capturedSoFar
              + 1
              + (isPromotion(board, turn)
                  ? 0
                  : CheckersMoves.maxCapturesFrom(
                      after, turn.end(), after.getPiece(turn.end()).orElseThrow()));
      return possible < required
          ? Optional.of("Debe elegir una secuencia de captura máxima")
          : Optional.empty();
    }

    private static boolean isPromotion(Board board, Turn turn) {
      Piece piece = board.getPiece(turn.start()).orElseThrow();
      return piece.type() == CheckersPieceType.MAN
          && CheckersMoves.isPromotionRow(turn.end(), piece.team(), board.rows());
    }
  }
}
